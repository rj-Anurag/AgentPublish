import { create } from 'zustand';
import { api } from '../lib/api';

export type PlatformType = 'DEVTO' | 'HASHNODE' | 'LINKEDIN' | 'TWITTER' | 'MEDIUM' | 'SUBSTACK' | 'WORDPRESS' | 'GHOST';

export type DashboardData = {
  totalPosts: number;
  successfulPublishes: number;
  failedPublishes: number;
  platformPostCounts: Record<string, number>;
  recentPosts: Array<{ title: string; platform: string; url?: string; date?: string; status: string }>;
};

interface User {
  id: string;
  email: string;
  name: string;
  picture: string;
}

interface AppState {
  user: User | null;
  isAuthenticated: boolean;
  authChecked: boolean;
  setUser: (user: User | null) => void;

  dashboardData: DashboardData | null;
  dashboardError: string;
  isDashboardLoading: boolean;
  isDashboardFetching: boolean;
  fetchDashboard: (options?: { silent?: boolean }) => Promise<void>;
  clearDashboard: () => void;
  
  sidebarOpen: boolean;
  setSidebarOpen: (open: boolean) => void;
  toggleSidebar: () => void;
  
  connectedPlatforms: PlatformType[];
  setConnectedPlatforms: (platforms: PlatformType[]) => void;
  connectPlatform: (platform: PlatformType) => void;
  disconnectPlatform: (platform: PlatformType) => void;
  initApp: () => Promise<void>;
}

export const useAppStore = create<AppState>((set, get) => ({
  user: null,
  isAuthenticated: false,
  authChecked: false,
  setUser: (user) => set({ user, isAuthenticated: !!user }),

  dashboardData: null,
  dashboardError: '',
  isDashboardLoading: false,
  isDashboardFetching: false,
  fetchDashboard: async (options) => {
    const hasCachedData = !!get().dashboardData;
    const silent = options?.silent ?? hasCachedData;

    set({
      dashboardError: '',
      isDashboardLoading: !silent && !hasCachedData,
      isDashboardFetching: silent || hasCachedData,
    });

    try {
      const dashboardData = await api.getDashboard();
      set({ dashboardData, dashboardError: '' });
    } catch (e: any) {
      set({ dashboardError: e?.message || 'Failed to fetch dashboard' });
    } finally {
      set({ isDashboardLoading: false, isDashboardFetching: false });
    }
  },
  clearDashboard: () => set({
    dashboardData: null,
    dashboardError: '',
    isDashboardLoading: false,
    isDashboardFetching: false,
  }),

  sidebarOpen: true,
  setSidebarOpen: (open) => set({ sidebarOpen: open }),
  toggleSidebar: () => set((state) => ({ sidebarOpen: !state.sidebarOpen })),
  
  connectedPlatforms: [],
  setConnectedPlatforms: (platforms) => set({ connectedPlatforms: platforms }),
  connectPlatform: (platform) => set((state) => ({
    connectedPlatforms: state.connectedPlatforms.includes(platform)
      ? state.connectedPlatforms
      : [...state.connectedPlatforms, platform]
  })),
  disconnectPlatform: (platform) => set((state) => ({
    connectedPlatforms: state.connectedPlatforms.filter(p => p !== platform)
  })),
  
  initApp: async () => {
    try {
      const token = localStorage.getItem('openflux_token');
      if (!token) {
        set({ user: null, isAuthenticated: false, connectedPlatforms: [], authChecked: true });
        get().clearDashboard();
        return;
      }

      // Try to fetch user first
      try {
        const user = await api.getProfile();
        set({ user, isAuthenticated: true });
      } catch (e) {
        localStorage.removeItem('openflux_token');
        set({ user: null, isAuthenticated: false, connectedPlatforms: [] });
        get().clearDashboard();
        return; // Not logged in
      }

      const status = await api.getCredentialStatus();
      const connected = Object.entries(status)
        .filter((entry) => entry[1])
        .map(([platform]) => platform as PlatformType);
      set({ connectedPlatforms: connected });
    } catch (e) {
      console.error('Failed to init app', e);
    } finally {
      set({ authChecked: true });
    }
  }
}));

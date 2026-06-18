import type { PlatformType } from '../store/useAppStore';

// Set VITE_API_BASE_URL (e.g. https://agentpublish-backend.onrender.com) when the
// frontend and backend are hosted on different domains (Vercel + Render).
// Leave unset when using Nginx reverse-proxy (Docker Compose).
const API_ORIGIN = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '';
const BASE_URL = `${API_ORIGIN}/api`;

const DEFAULT_DEV_BACKEND = `${window.location.protocol}//127.0.0.1:8080`;

export const resolveMediaUrl = (url?: string) => {
  if (!url) return '';
  if (/^https?:\/\//i.test(url)) return url;
  if (url.startsWith('/')) {
    // API_ORIGIN is set  → separate-domain deployment (Vercel + Render)
    if (API_ORIGIN) return `${API_ORIGIN}${url}`;
    // DEV without VITE_API_BASE_URL → Vite dev server proxying to local backend
    if (import.meta.env.DEV) {
      const origin = (import.meta.env.VITE_BACKEND_ORIGIN as string | undefined) || DEFAULT_DEV_BACKEND;
      return `${origin}${url}`;
    }
    // Docker Compose → Nginx handles /uploads on the same origin
    return url;
  }
  return url;
};

const getHeaders = (headers: Record<string, string> = {}) => {
  const token = localStorage.getItem('openflux_token');
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
};

export const api = {
  // Auth
  async login(email: string, password: string) {
    const res = await fetch(`${BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.message || 'Login failed');
    }
    return res.json();
  },

  async register(email: string, password: string, name?: string) {
    const res = await fetch(`${BASE_URL}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password, name }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.message || 'Registration failed');
    }
    return res.json();
  },

  async requestOtp(email: string) {
    const res = await fetch(`${BASE_URL}/auth/otp/request`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email }),
    });
    if (!res.ok) throw new Error('Failed to send verification code');
    return res.json();
  },

  async verifyOtp(email: string, code: string) {
    const res = await fetch(`${BASE_URL}/auth/otp/verify`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, code }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.message || 'Invalid or expired verification code');
    }
    return res.json();
  },

  async getProfile() {
    const res = await fetch(`${BASE_URL}/auth/me`, {
      headers: getHeaders()
    });
    if (!res.ok) throw new Error('Not authenticated');
    return res.json();
  },

  async updateProfile(name: string, picture?: string) {
    const res = await fetch(`${BASE_URL}/auth/profile`, {
      method: 'PATCH',
      headers: getHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ name, picture }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.detail || err.message || 'Failed to update profile');
    }
    return res.json();
  },

  async confirmEmailChange(email: string, code: string) {
    const res = await fetch(`${BASE_URL}/auth/profile/email/confirm`, {
      method: 'POST',
      headers: getHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ email, code }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.detail || err.message || 'Failed to confirm email change');
    }
    return res.json();
  },

  async logout() {
    await fetch(`${BASE_URL}/auth/logout`, { 
      method: 'POST',
      headers: getHeaders()
    });
    localStorage.removeItem('openflux_token');
    window.location.href = '/';
  },

  // Credentials
  async getCredentialStatus(): Promise<Record<PlatformType, boolean>> {
    const res = await fetch(`${BASE_URL}/credentials/status`, {
      headers: getHeaders()
    });
    if (!res.ok) throw new Error('Failed to fetch credential status');
    return res.json();
  },

  async storeCredential(
    platform: PlatformType,
    apiKey?: string,
    accessToken?: string,
    publicationId?: string,
    extra: Record<string, string> = {}
  ) {
    const body: Record<string, string> = { platform };
    if (apiKey) body.apiKey = apiKey;
    if (accessToken) body.accessToken = accessToken;
    if (publicationId) body.publicationId = publicationId;
    Object.entries(extra).forEach(([key, value]) => {
      if (value) body[key] = value;
    });
    
    const res = await fetch(`${BASE_URL}/credentials`, {
      method: 'POST',
      headers: getHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify(body),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.message || `Failed to store credential (HTTP ${res.status})`);
    }
    return res.json();
  },

  async deleteCredential(platform: PlatformType) {
    const res = await fetch(`${BASE_URL}/credentials/${platform}`, {
      method: 'DELETE',
      headers: getHeaders()
    });
    if (!res.ok && res.status !== 204) throw new Error('Failed to delete credential');
  },

  // Content & Publish
  async createContent(title: string, bodyMarkdown: string, tags: string[] = []) {
    const res = await fetch(`${BASE_URL}/content`, {
      method: 'POST',
      headers: getHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ title, bodyMarkdown, tags }),
    });
    if (!res.ok) throw new Error('Failed to create content');
    return res.json();
  },

  async publish(contentId: string, platforms: PlatformType[]) {
    const res = await fetch(`${BASE_URL}/publish`, {
      method: 'POST',
      headers: getHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ contentId, platforms }),
    });
    if (!res.ok) throw new Error('Failed to publish content');
    return res.json();
  },

  async getDashboard() {
    const res = await fetch(`${BASE_URL}/insights/dashboard`, { headers: getHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.detail || err.message || `Failed to fetch dashboard (HTTP ${res.status})`);
    }
    return res.json();
  },

  async getAnalytics() {
    const res = await fetch(`${BASE_URL}/insights/analytics`, { headers: getHeaders() });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.detail || err.message || `Failed to fetch analytics (HTTP ${res.status})`);
    }
    return res.json();
  },

  async getNotifications() {
    const res = await fetch(`${BASE_URL}/notifications`, { headers: getHeaders() });
    if (!res.ok) throw new Error('Failed to fetch notifications');
    return res.json();
  },

  async markNotificationsRead() {
    const res = await fetch(`${BASE_URL}/notifications/read`, {
      method: 'POST',
      headers: getHeaders()
    });
    if (!res.ok) throw new Error('Failed to mark notifications read');
    return res.json();
  },

  async uploadImage(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    const res = await fetch(`${BASE_URL}/uploads`, {
      method: 'POST',
      headers: getHeaders(),
      body: formData,
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.detail || err.message || `Failed to upload image (HTTP ${res.status})`);
    }
    const data = await res.json().catch(() => ({}));
    if (data?.url) {
      data.url = resolveMediaUrl(data.url);
    }
    return data;
  }
};

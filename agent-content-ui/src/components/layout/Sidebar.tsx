
import { NavLink } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Cpu, LayoutDashboard, PenSquare, Share2, LineChart, Settings, Menu } from 'lucide-react';
import { useAppStore } from '../../store/useAppStore';
import { cn } from '../../lib/utils';
import { resolveMediaUrl } from '../../lib/api';

const navItems = [
  { icon: LayoutDashboard, label: 'Dashboard', path: '/dashboard' },
  { icon: PenSquare, label: 'Create Post', path: '/create' },
  { icon: Share2, label: 'Platforms', path: '/platforms' },
  { icon: LineChart, label: 'Analytics', path: '/analytics' },
  { icon: Settings, label: 'Settings', path: '/settings' },
];

export function Sidebar() {
  const { sidebarOpen, toggleSidebar, user } = useAppStore();

  return (
    <motion.aside
      animate={{ width: sidebarOpen ? 260 : 80 }}
      className="z-50 flex h-screen shrink-0 flex-col border-r border-white/10 bg-black/45 shadow-[16px_0_80px_rgba(0,0,0,0.32)] backdrop-blur-2xl"
    >
      <div className="flex items-center justify-between p-6">
        {sidebarOpen && (
          <NavLink
            to="/dashboard"
            className="flex items-center gap-3 text-xl font-black text-stone-50"
          >
            <span className="flex h-9 w-9 items-center justify-center rounded-xl border border-gold-300/30 bg-gold-300/10 text-gold-200">
              <Cpu size={18} />
            </span>
            Openflux
          </NavLink>
        )}
        <button onClick={toggleSidebar} className="rounded-lg p-2 text-stone-500 transition-colors hover:bg-white/10 hover:text-gold-200">
          <Menu size={20} />
        </button>
      </div>

      <nav className="flex-1 px-4 py-6 space-y-2">
        {navItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) => cn(
              "group relative flex items-center gap-4 overflow-hidden rounded-xl px-4 py-3 transition-all duration-300",
              isActive ? "text-stone-50" : "text-stone-500 hover:bg-white/5 hover:text-stone-100"
            )}
          >
            {({ isActive }) => (
              <>
                {isActive && (
                  <motion.div
                    layoutId="active-nav"
                    className="absolute inset-0 -z-10 rounded-xl border border-gold-300/25 bg-gradient-to-r from-gold-300/15 to-agave-300/10"
                    transition={{ type: "spring", stiffness: 300, damping: 30 }}
                  />
                )}
                <item.icon size={22} className={cn("shrink-0 transition-colors", isActive && "text-gold-200")} />
                {sidebarOpen && (
                  <motion.span
                    initial={{ opacity: 0, x: -10 }}
                    animate={{ opacity: 1, x: 0 }}
                    className="font-medium whitespace-nowrap"
                  >
                    {item.label}
                  </motion.span>
                )}
              </>
            )}
          </NavLink>
        ))}
      </nav>
      
      {sidebarOpen && (
        <div className="p-6">
           <div className="flex items-center gap-3 rounded-xl border border-white/10 bg-white/[0.055] p-4">
              <div className="flex h-10 w-10 items-center justify-center overflow-hidden rounded-full bg-gradient-to-tr from-agave-400 to-gold-300 font-bold text-black shadow-[0_0_18px_rgba(180,157,92,0.35)]">
                {user?.picture ? (
                  <img src={resolveMediaUrl(user.picture)} alt="Profile" className="h-full w-full object-cover" />
                ) : (
                  <span>{(user?.name || user?.email || 'U').charAt(0).toUpperCase()}</span>
                )}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-white truncate">{user?.name || 'User'}</p>
                <p className="text-xs text-gray-400 truncate">{user?.email || 'Creator'}</p>
              </div>
           </div>
        </div>
      )}
    </motion.aside>
  );
}

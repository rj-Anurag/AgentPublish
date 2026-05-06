
import { Bell, LogOut, Search } from 'lucide-react';
import { motion } from 'framer-motion';
import { useEffect, useState } from 'react';
import { api } from '../../lib/api';

type Notification = {
  id: string;
  message: string;
  read: boolean;
  createdAt: string;
};

export function Topbar() {
  const [open, setOpen] = useState(false);
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);

  const loadNotifications = () => {
    api.getNotifications()
      .then((res) => {
        setNotifications(res.notifications ?? []);
        setUnreadCount(res.unreadCount ?? 0);
      })
      .catch(() => {
        setNotifications([]);
        setUnreadCount(0);
      });
  };

  useEffect(() => {
    loadNotifications();
    const interval = window.setInterval(loadNotifications, 15000);
    return () => window.clearInterval(interval);
  }, []);

  const toggleNotifications = async () => {
    const next = !open;
    setOpen(next);
    if (next) {
      await api.markNotificationsRead().catch(() => undefined);
      loadNotifications();
    }
  };

  return (
    <header className="sticky top-0 z-40 flex h-20 items-center justify-between border-b border-white/10 bg-black/45 px-8 backdrop-blur-2xl">
      <div className="relative w-96 max-w-[52vw]">
        <div className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-stone-500">
          <Search size={18} />
        </div>
        <input 
          type="text" 
          placeholder="Search content, platforms..." 
          className="glass-input w-full border-white/10 bg-black/25 pl-10 focus:bg-black/40"
        />
      </div>
      
      <div className="flex items-center gap-4">
        <motion.button
          whileHover={{ scale: 1.04 }}
          whileTap={{ scale: 0.96 }}
          onClick={() => api.logout()}
          className="inline-flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.04] px-3 py-2 text-sm font-bold text-stone-400 transition-colors hover:text-gold-200"
        >
          <LogOut size={16} />
          Logout
        </motion.button>
        <motion.button 
          whileHover={{ scale: 1.1 }}
          whileTap={{ scale: 0.95 }}
          onClick={toggleNotifications}
          className="relative rounded-xl border border-white/10 bg-white/[0.04] p-2 text-stone-400 transition-colors hover:text-gold-200"
        >
          <Bell size={20} />
          {unreadCount > 0 && <span className="absolute right-1.5 top-1.5 h-2 w-2 rounded-full bg-clay-200 shadow-[0_0_8px_rgba(183,102,82,0.8)]"></span>}
        </motion.button>
        {open && (
          <div className="absolute right-8 top-20 w-96 rounded-2xl border border-white/10 bg-[#080706]/95 p-4 shadow-[0_24px_80px_rgba(0,0,0,0.5)] backdrop-blur-2xl">
            <h3 className="mb-3 text-sm font-black uppercase tracking-[0.2em] text-gold-200">Recent actions</h3>
            <div className="max-h-80 space-y-3 overflow-y-auto">
              {notifications.length === 0 && <p className="text-sm text-stone-500">No notifications yet.</p>}
              {notifications.map((notification) => (
                <div key={notification.id} className="rounded-xl border border-white/10 bg-white/[0.04] p-3">
                  <p className="text-sm font-medium text-stone-200">{notification.message}</p>
                  <p className="mt-1 text-xs text-stone-600">{new Date(notification.createdAt).toLocaleString()}</p>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </header>
  );
}

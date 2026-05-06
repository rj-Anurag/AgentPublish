import { useEffect, useRef } from 'react';
import { AnimatedLayout } from '../components/layout/AnimatedLayout';
import { GlassCard } from '../components/ui/GlassCard';
import { NeonButton } from '../components/ui/NeonButton';
import { AlertCircle, BarChart3, CheckCircle2, FileText, Network, Radio, Rocket } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { platformsInfo } from '../lib/platforms';
import { useAppStore } from '../store/useAppStore';

export function Dashboard() {
  const navigate = useNavigate();
  const hasFetchedRef = useRef(false);
  const {
    dashboardData: data,
    dashboardError: error,
    isDashboardLoading,
    isDashboardFetching,
    fetchDashboard,
  } = useAppStore();

  useEffect(() => {
    if (hasFetchedRef.current) return;
    hasFetchedRef.current = true;
    fetchDashboard({ silent: !!data });
  }, [fetchDashboard, data]);

  const stats = [
    { label: 'Total Posts', value: data?.totalPosts ?? 0, icon: FileText, color: 'text-gold-200', bg: 'bg-gold-300/10' },
    { label: 'Published Routes', value: data?.successfulPublishes ?? 0, icon: CheckCircle2, color: 'text-agave-100', bg: 'bg-agave-300/10' },
    { label: 'Failed Syncs', value: data?.failedPublishes ?? 0, icon: AlertCircle, color: 'text-clay-100', bg: 'bg-clay-200/10' },
  ];

  return (
    <AnimatedLayout>
      <div className="mb-8 flex flex-col justify-between gap-6 lg:flex-row lg:items-end">
        <div>
          <p className="text-xs font-black uppercase tracking-[0.32em] text-agave-100">Command Center</p>
          <h1 className="mt-3 text-5xl font-black tracking-tight text-stone-50">Welcome Back</h1>
          <p className="mt-2 text-stone-500">Live content and publishing data from your account.</p>
        </div>
        <NeonButton onClick={() => navigate('/create')} variant="gold" className="px-7 py-3">
          <Rocket size={18} />
          New Post
        </NeonButton>
      </div>

      {isDashboardFetching && data && (
        <div className="mb-4 inline-flex items-center gap-2 rounded-full border border-agave-300/25 bg-agave-300/10 px-3 py-1 text-xs font-bold uppercase tracking-[0.12em] text-agave-100">
          <span className="h-2 w-2 animate-pulse rounded-full bg-agave-300" />
          Refreshing data...
        </div>
      )}

      {isDashboardLoading && !data ? (
        <div className="mb-6 rounded-xl border border-white/10 bg-black/30 p-6 text-stone-400">Loading dashboard data...</div>
      ) : null}

      {error && <div className="mb-6 rounded-xl border border-clay-200/30 bg-clay-200/10 p-4 text-clay-100">{error}</div>}

      <div className="mb-8 grid grid-cols-1 gap-6 md:grid-cols-3">
        {stats.map((stat) => (
          <GlassCard key={stat.label} hoverEffect className="border-white/10 bg-black/30">
            <div className="flex items-center gap-4">
              <div className={`rounded-xl border border-white/10 p-3 ${stat.bg} ${stat.color}`}>
                <stat.icon size={24} />
              </div>
              <div>
                <p className="text-sm font-bold uppercase tracking-[0.16em] text-stone-500">{stat.label}</p>
                <p className="text-3xl font-black text-stone-50">{stat.value}</p>
              </div>
            </div>
          </GlassCard>
        ))}
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <GlassCard className="col-span-2">
          <div className="mb-6 flex items-center justify-between">
            <h2 className="text-xl font-black text-stone-50">Recent Posts</h2>
            <span className="rounded-full border border-agave-300/25 bg-agave-300/10 px-3 py-1 text-xs font-bold uppercase tracking-[0.16em] text-agave-100">Real ledger</span>
          </div>
          <div className="space-y-4">
            {(data?.recentPosts ?? []).length === 0 && <p className="text-stone-500">No published activity yet. Create a post and publish it to populate this list.</p>}
            {(data?.recentPosts ?? []).map((activity, i) => (
              <motion.a
                href={activity.url || undefined}
                target="_blank"
                rel="noreferrer"
                key={`${activity.title}-${i}`}
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: i * 0.05 }}
                className="flex items-center justify-between rounded-xl border border-white/10 bg-black/25 p-4 transition-colors hover:border-gold-300/25 hover:bg-gold-300/[0.055]"
              >
                <div>
                  <h3 className="mb-1 font-bold text-stone-100">{activity.title}</h3>
                  <div className="flex flex-wrap items-center gap-3 text-sm text-stone-500">
                    <span>{activity.date ? new Date(activity.date).toLocaleString() : 'Queued'}</span>
                    <span className="text-stone-700">•</span>
                    <span className="rounded border border-white/10 bg-white/[0.055] px-2 py-0.5 text-xs text-stone-300">{activity.platform}</span>
                  </div>
                </div>
                <div className="rounded-full border border-agave-300/25 bg-agave-300/10 px-3 py-1 text-xs font-bold text-agave-100">{activity.status}</div>
              </motion.a>
            ))}
          </div>
        </GlassCard>

        <GlassCard>
          <div className="mb-6 flex items-center gap-3">
            <Network className="text-gold-200" size={22} />
            <h2 className="text-xl font-black text-stone-50">Platform Counts</h2>
          </div>
          <div className="space-y-4">
            {platformsInfo.map((platform) => (
              <div key={platform.id} className="flex items-center justify-between rounded-xl border border-white/10 bg-black/25 p-3">
                <div className="flex items-center gap-3">
                  <span className="flex h-9 w-9 items-center justify-center rounded-lg border border-white/10 bg-white/[0.05] text-xs font-black text-stone-100">{platform.mark}</span>
                  <span className="text-stone-300">{platform.name}</span>
                </div>
                <div className="flex items-center gap-2">
                  <Radio size={14} className="text-agave-300" />
                  <span className="text-sm text-stone-500">{data?.platformPostCounts?.[platform.id] ?? 0}</span>
                </div>
              </div>
            ))}
          </div>
        </GlassCard>
      </div>

      <GlassCard className="mt-6">
        <div className="mb-6 flex items-center gap-3">
          <BarChart3 className="text-gold-200" />
          <h2 className="text-xl font-black text-stone-50">Distribution Pulse</h2>
        </div>
        <div className="flex h-24 items-end gap-3">
          {platformsInfo.map((platform, index) => {
            const height = Math.max(8, Math.min(100, (data?.platformPostCounts?.[platform.id] ?? 0) * 18));
            return (
              <motion.div key={platform.id} className="flex-1 rounded-t-lg bg-gradient-to-t from-agave-400 via-gold-300 to-gold-100" initial={{ height: 0 }} animate={{ height: `${height}%` }} transition={{ delay: index * 0.05 }} />
            );
          })}
        </div>
      </GlassCard>
    </AnimatedLayout>
  );
}

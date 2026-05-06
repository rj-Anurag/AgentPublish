import { useEffect, useRef, useState } from 'react';
import { AnimatedLayout } from '../components/layout/AnimatedLayout';
import { GlassCard } from '../components/ui/GlassCard';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar } from 'recharts';
import { BarChart3, Radio } from 'lucide-react';
import { api } from '../lib/api';
import { platformsInfo } from '../lib/platforms';

type AnalyticsData = {
  totalPosts: number;
  platformPostCounts: Record<string, number>;
  trends: Array<{ label: string; posts: number }>;
};

const tooltipStyle = {
  backgroundColor: 'rgba(8,7,6,0.94)',
  borderColor: 'rgba(180,157,92,0.22)',
  borderRadius: '12px',
  color: '#f5f5f4',
};

export function Analytics() {
  const [data, setData] = useState<AnalyticsData | null>(null);
  const [error, setError] = useState('');
  const hasFetchedRef = useRef(false);

  useEffect(() => {
    if (hasFetchedRef.current) return;
    hasFetchedRef.current = true;
    api.getAnalytics().then(setData).catch((err) => setError(err.message));
  }, []);

  const trends = data?.trends?.length ? data.trends : [{ label: new Date().toISOString().slice(0, 10), posts: 0 }];
  const platformBars = platformsInfo.map((p) => ({
    label: p.mark,
    name: p.name,
    posts: data?.platformPostCounts?.[p.id] ?? 0,
  }));
  const formatDateLabel = (label: string) => {
    const d = new Date(label);
    return Number.isNaN(d.getTime()) ? label : d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
  };

  return (
    <AnimatedLayout>
      <div className="mb-8 flex flex-col justify-between gap-6 lg:flex-row lg:items-end">
        <div>
          <p className="text-xs font-black uppercase tracking-[0.32em] text-agave-100">Analytics & Insights</p>
          <h1 className="mt-3 text-5xl font-black tracking-tight text-stone-50">Analytics Overview</h1>
          <p className="mt-2 text-stone-500">Real data from your content ledger and connected publishing routes.</p>
        </div>
        <div className="flex items-center gap-2 rounded-full border border-agave-300/25 bg-agave-300/10 px-4 py-2 text-sm font-bold text-agave-100">
          <Radio size={16} />
          Live signal
        </div>
      </div>

      {error && <div className="mb-6 rounded-xl border border-clay-200/30 bg-clay-200/10 p-4 text-clay-100">{error}</div>}

      <div className="mb-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
        <GlassCard className="flex h-96 flex-col">
          <div className="mb-6 flex items-center gap-3">
            <BarChart3 className="text-gold-200" />
            <h3 className="text-lg font-black text-stone-50">Posts Over Time</h3>
          </div>
          <div className="w-full flex-1">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={trends}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.08)" />
                <XAxis dataKey="label" stroke="#78716c" tickFormatter={formatDateLabel} />
                <YAxis stroke="#78716c" />
                <Tooltip
                  contentStyle={tooltipStyle}
                  itemStyle={{ color: '#f3e4b1' }}
                  labelFormatter={(value) => `Date: ${value}`}
                  formatter={(value) => [`${value} posts`, 'Posts']}
                />
                <Line type="monotone" dataKey="posts" stroke="#d5bd73" strokeWidth={3} dot={{ r: 4, fill: '#d5bd73' }} activeDot={{ r: 6 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </GlassCard>

        <GlassCard className="flex h-96 flex-col">
          <div className="mb-6 flex items-center gap-3">
            <BarChart3 className="text-agave-300" />
            <h3 className="text-lg font-black text-stone-50">Posts by Platform</h3>
          </div>
          <div className="w-full flex-1">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={platformBars}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.08)" />
                <XAxis dataKey="label" stroke="#78716c" />
                <YAxis stroke="#78716c" />
                <Tooltip
                  contentStyle={tooltipStyle}
                  cursor={{ fill: 'rgba(180,157,92,0.08)' }}
                  labelFormatter={(value) => {
                    const bar = platformBars.find((item) => item.label === value);
                    return bar ? `Platform: ${bar.name}` : `Platform: ${value}`;
                  }}
                  formatter={(value) => [`${value} posts`, 'Posts']}
                />
                <Bar dataKey="posts" fill="#8da779" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </GlassCard>
      </div>

      <div className="grid gap-6 md:grid-cols-4">
        {[
          ['Total Posts', data?.totalPosts ?? 0],
          ['Platforms', Object.values(data?.platformPostCounts ?? {}).filter(Boolean).length],
          ['Trend Days', trends.length],
          ['Published Posts', trends.reduce((acc, point) => acc + point.posts, 0)],
        ].map(([label, value]) => (
          <GlassCard key={label as string} className="bg-black/30">
            <div className="text-3xl font-black text-gold-200">{value as number}</div>
            <div className="mt-1 text-xs font-black uppercase tracking-[0.2em] text-stone-500">{label as string}</div>
          </GlassCard>
        ))}
      </div>
    </AnimatedLayout>
  );
}

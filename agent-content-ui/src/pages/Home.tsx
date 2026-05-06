import { useEffect } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import { useAppStore } from '../store/useAppStore';
import {
  ArrowRight,
  BarChart3,
  Check,
  ChevronRight,
  Clock3,
  Cpu,
  Database,
  Edit3,
  Eye,
  Gauge,
  LockKeyhole,
  Network,
  PenTool,
  Radio,
  Rocket,
  ShieldCheck,
  Sparkles,
  Workflow,
} from 'lucide-react';

type Platform = {
  label: string;
  mark: string;
  status: 'Connected' | 'Not Connected';
  metric: string;
};

const platforms: Platform[] = [
  { label: 'LinkedIn', mark: 'in', status: 'Connected', metric: '42k reach' },
  { label: 'Dev.to', mark: 'DEV', status: 'Connected', metric: '18k reads' },
  { label: 'Medium', mark: 'M', status: 'Connected', metric: '12k claps' },
  { label: 'Hashnode', mark: 'H', status: 'Connected', metric: '9k views' },
  { label: 'X', mark: 'X', status: 'Not Connected', metric: 'standby' },
  { label: 'Substack', mark: 'S', status: 'Connected', metric: '6k opens' },
];

const workflow = [
  {
    icon: PenTool,
    title: 'Write',
    copy: 'Draft once inside a focused AI editor tuned for long-form essays, launch threads, and developer posts.',
  },
  {
    icon: Workflow,
    title: 'Select Platforms',
    copy: 'Choose destinations, adjust formatting, and preview how the content will feel in each native surface.',
  },
  {
    icon: Rocket,
    title: 'Publish',
    copy: 'Trigger an orchestrated release with platform-specific transforms, retries, and status intelligence.',
  },
];

const valueCards = [
  {
    icon: Clock3,
    title: 'Save Time',
    copy: 'Collapse hours of manual formatting, copying, and cross-posting into one controlled release.',
  },
  {
    icon: ShieldCheck,
    title: 'Centralized Control',
    copy: 'Keep credentials, drafts, approvals, and publishing history governed from a single command layer.',
  },
  {
    icon: Network,
    title: 'Seamless Distribution',
    copy: 'Route finished content through the right networks with intelligent adaptation and live feedback.',
  },
];

const chartBars = [58, 82, 64, 92, 76, 88, 70, 96];

function PlatformSigil({ platform, index }: { platform: Platform; index: number }) {
  const angle = (index / platforms.length) * Math.PI * 2;
  const x = Math.cos(angle) * 45;
  const y = Math.sin(angle) * 36;

  return (
    <motion.div
      className="absolute left-1/2 top-1/2 flex h-16 w-16 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-2xl border border-agave-300/25 bg-stone-950/70 text-sm font-black text-stone-100 shadow-[0_18px_60px_rgba(0,0,0,0.45)] backdrop-blur-xl md:h-20 md:w-20"
      initial={{ opacity: 0, scale: 0.7 }}
      animate={{
        opacity: 1,
        scale: 1,
        x: [`${x * 0.72}vw`, `${x * 0.77}vw`, `${x * 0.72}vw`],
        y: [`${y * 0.72}vh`, `${y * 0.65}vh`, `${y * 0.72}vh`],
      }}
      transition={{
        opacity: { delay: 0.25 + index * 0.12 },
        scale: { delay: 0.25 + index * 0.12 },
        x: { duration: 8 + index, repeat: Infinity, ease: 'easeInOut' },
        y: { duration: 7 + index, repeat: Infinity, ease: 'easeInOut' },
      }}
      whileHover={{ scale: 1.08, borderColor: 'rgba(180, 157, 92, 0.7)' }}
    >
      <span className="absolute inset-1 rounded-xl border border-white/5 bg-gradient-to-br from-white/[0.11] to-transparent" />
      <span className="relative tracking-tight">{platform.mark}</span>
    </motion.div>
  );
}

function HeroSection() {
  const navigate = useNavigate();
  const { isAuthenticated } = useAppStore();
  const mouseX = useMotionValue(0);
  const mouseY = useMotionValue(0);
  const smoothX = useSpring(mouseX, { damping: 30, stiffness: 120 });
  const smoothY = useSpring(mouseY, { damping: 30, stiffness: 120 });
  const coreX = useTransform(smoothX, [-500, 500], [-18, 18]);
  const coreY = useTransform(smoothY, [-500, 500], [-12, 12]);
  const ctaTarget = isAuthenticated ? '/dashboard' : '/login';

  useEffect(() => {
    const handleMove = (event: MouseEvent) => {
      mouseX.set(event.clientX - window.innerWidth / 2);
      mouseY.set(event.clientY - window.innerHeight / 2);
    };

    window.addEventListener('mousemove', handleMove);
    return () => window.removeEventListener('mousemove', handleMove);
  }, [mouseX, mouseY]);

  return (
    <section className="relative flex min-h-screen items-center overflow-hidden border-b border-white/10 bg-luxury-noise px-6 py-24">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_50%_25%,rgba(90,122,94,0.24),transparent_28%),radial-gradient(circle_at_75%_20%,rgba(180,157,92,0.13),transparent_22%),linear-gradient(140deg,#030303_0%,#11100d_47%,#070808_100%)]" />
      <div className="absolute inset-0 opacity-[0.22] [background-image:linear-gradient(115deg,transparent_0%,rgba(255,255,255,0.08)_48%,transparent_52%),repeating-linear-gradient(90deg,rgba(255,255,255,0.05)_0_1px,transparent_1px_28px)]" />
      <div className="absolute bottom-0 left-0 h-48 w-full bg-gradient-to-t from-black to-transparent" />

      <div className="container relative z-10 mx-auto grid min-h-[78vh] items-center gap-14 lg:grid-cols-[0.95fr_1.05fr]">
        <motion.div
          initial={{ opacity: 0, y: 28 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8 }}
          className="max-w-3xl"
        >
          <div className="mb-8 inline-flex items-center gap-3 rounded-full border border-agave-300/25 bg-black/35 px-4 py-2 text-xs font-bold uppercase tracking-[0.28em] text-agave-100 shadow-[0_0_30px_rgba(90,122,94,0.2)] backdrop-blur-xl">
            <span className="h-2 w-2 rounded-full bg-agave-300 shadow-[0_0_14px_rgba(141,167,121,0.9)]" />
            AI Publishing Core
          </div>

          <h1 className="max-w-4xl text-6xl font-black leading-[0.92] tracking-tight text-stone-50 md:text-8xl">
            Write Once.
            <span className="block bg-gradient-to-r from-stone-50 via-gold-200 to-stone-400 bg-clip-text text-transparent">
              Publish Everywhere.
            </span>
          </h1>

          <p className="mt-8 max-w-2xl text-lg leading-8 text-stone-300 md:text-xl">
            A high-control content command center that transforms one polished draft into platform-native releases across every network you care about.
          </p>

          <div className="mt-10 flex flex-col gap-4 sm:flex-row">
            <motion.button
              onClick={() => navigate(ctaTarget)}
              className="gold-shimmer group relative inline-flex items-center justify-center gap-3 overflow-hidden rounded-xl border border-gold-300/50 bg-gold-300 px-8 py-4 text-sm font-black uppercase tracking-[0.18em] text-black shadow-[0_0_35px_rgba(180,157,92,0.35)]"
              whileHover={{ y: -3 }}
              whileTap={{ scale: 0.98 }}
            >
              Enter Command Center
              <ArrowRight size={18} className="transition-transform group-hover:translate-x-1" />
            </motion.button>
            <motion.button
              onClick={() => navigate(ctaTarget)}
              className="inline-flex items-center justify-center gap-3 rounded-xl border border-white/12 bg-white/[0.06] px-8 py-4 text-sm font-bold uppercase tracking-[0.18em] text-stone-100 backdrop-blur-xl transition hover:border-agave-300/40 hover:bg-agave-300/10"
              whileHover={{ y: -3 }}
              whileTap={{ scale: 0.98 }}
            >
              <Network size={18} />
              Connect Workflow
            </motion.button>
          </div>
        </motion.div>

        <motion.div style={{ x: coreX, y: coreY }} className="relative min-h-[560px]">
          <div className="absolute inset-0 rounded-full bg-[radial-gradient(circle,rgba(180,157,92,0.16),transparent_55%)] blur-2xl" />
          <div className="absolute left-1/2 top-1/2 h-[410px] w-[410px] -translate-x-1/2 -translate-y-1/2 rounded-full border border-agave-300/15 md:h-[520px] md:w-[520px]" />
          <div className="absolute left-1/2 top-1/2 h-[270px] w-[270px] -translate-x-1/2 -translate-y-1/2 rounded-full border border-gold-300/20 md:h-[360px] md:w-[360px]" />

          {platforms.map((platform, index) => (
            <PlatformSigil key={platform.label} platform={platform} index={index} />
          ))}

          <motion.div
            className="publishing-core absolute left-1/2 top-1/2 flex h-48 w-48 -translate-x-1/2 -translate-y-1/2 flex-col items-center justify-center rounded-full border border-gold-200/40 bg-black/70 text-center shadow-[0_0_90px_rgba(180,157,92,0.34)] backdrop-blur-2xl md:h-60 md:w-60"
            animate={{ boxShadow: ['0 0 55px rgba(180,157,92,0.22)', '0 0 105px rgba(180,157,92,0.42)', '0 0 55px rgba(180,157,92,0.22)'] }}
            transition={{ duration: 4, repeat: Infinity, ease: 'easeInOut' }}
          >
            <div className="absolute inset-3 rounded-full border border-white/10" />
            <Cpu className="mb-4 text-gold-200" size={42} />
            <span className="text-xs font-black uppercase tracking-[0.28em] text-agave-100">Publishing</span>
            <span className="mt-1 text-3xl font-black text-stone-50">Core</span>
          </motion.div>

          <div className="data-line data-line-1" />
          <div className="data-line data-line-2" />
          <div className="data-line data-line-3" />
          <div className="data-line data-line-4" />
        </motion.div>
      </div>
    </section>
  );
}

function WorkflowSection() {
  return (
    <section className="relative overflow-hidden bg-[#050505] px-6 py-28">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,rgba(138,61,47,0.18),transparent_28%),radial-gradient(circle_at_78%_65%,rgba(90,122,94,0.18),transparent_30%)]" />
      <div className="container relative mx-auto">
        <div className="mb-16 max-w-3xl">
          <p className="text-sm font-black uppercase tracking-[0.35em] text-clay-200">About & Workflow</p>
          <h2 className="mt-4 text-4xl font-black tracking-tight text-stone-50 md:text-6xl">
            Intelligent distribution, engineered like a premium control surface.
          </h2>
        </div>

        <div className="relative grid gap-6 lg:grid-cols-3">
          <div className="absolute left-0 top-24 hidden h-px w-full bg-gradient-to-r from-transparent via-agave-300/45 to-transparent lg:block">
            <motion.div
              className="h-full w-44 bg-gradient-to-r from-transparent via-gold-200 to-transparent"
              animate={{ x: ['-20%', '720%'] }}
              transition={{ duration: 5, repeat: Infinity, ease: 'linear' }}
            />
          </div>
          {workflow.map((step, index) => (
            <motion.article
              key={step.title}
              initial={{ opacity: 0, y: 24 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, margin: '-100px' }}
              transition={{ delay: index * 0.12 }}
              className="relative rounded-2xl border border-white/10 bg-gradient-to-br from-white/[0.08] to-white/[0.025] p-8 shadow-[0_24px_80px_rgba(0,0,0,0.35)] backdrop-blur-xl"
            >
              <div className="mb-10 flex items-center justify-between">
                <div className="flex h-16 w-16 items-center justify-center rounded-xl border border-gold-300/25 bg-black/45 text-gold-200">
                  <step.icon size={28} />
                </div>
                <span className="text-xs font-black uppercase tracking-[0.25em] text-stone-600">0{index + 1}</span>
              </div>
              <h3 className="text-2xl font-black text-stone-50">{step.title}</h3>
              <p className="mt-4 leading-7 text-stone-400">{step.copy}</p>
            </motion.article>
          ))}
        </div>
      </div>
    </section>
  );
}

function CreationPreview() {
  return (
    <section className="relative overflow-hidden bg-black px-6 py-28">
      <div className="container mx-auto grid items-center gap-12 lg:grid-cols-[0.85fr_1.15fr]">
        <div>
          <p className="text-sm font-black uppercase tracking-[0.35em] text-agave-100">Content Creation Preview</p>
          <h2 className="mt-4 text-4xl font-black tracking-tight text-stone-50 md:text-6xl">
            Draft, adapt, and inspect every channel before release.
          </h2>
          <p className="mt-6 max-w-xl text-lg leading-8 text-stone-400">
            A glassmorphic editor pairs AI assistance with multi-platform previews, active-state gold cues, and precise publishing controls.
          </p>
        </div>

        <motion.div
          initial={{ opacity: 0, y: 30 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          className="rounded-2xl border border-white/10 bg-gradient-to-br from-stone-900/95 via-black/90 to-stone-950/95 p-4 shadow-[0_35px_120px_rgba(0,0,0,0.58)]"
        >
          <div className="rounded-xl border border-white/10 bg-white/[0.04] p-4 backdrop-blur-xl">
            <div className="mb-4 flex items-center justify-between border-b border-white/10 pb-4">
              <div className="flex items-center gap-2">
                <span className="h-3 w-3 rounded-full bg-clay-200" />
                <span className="h-3 w-3 rounded-full bg-gold-200" />
                <span className="h-3 w-3 rounded-full bg-agave-300" />
              </div>
              <div className="rounded-full border border-agave-300/30 bg-agave-300/10 px-3 py-1 text-xs font-bold uppercase tracking-[0.18em] text-agave-100">
                AI refine active
              </div>
            </div>

            <div className="grid gap-4 lg:grid-cols-[1fr_0.68fr]">
              <div className="rounded-xl border border-white/10 bg-black/45 p-5">
                <div className="mb-4 flex items-center gap-3 text-gold-200">
                  <Edit3 size={18} />
                  <span className="text-sm font-black uppercase tracking-[0.2em]">Master Draft</span>
                </div>
                <h3 className="text-2xl font-black text-stone-50">Launch notes: adaptive publishing engine</h3>
                <p className="mt-4 leading-7 text-stone-400">
                  Today we are introducing a calmer way to distribute content: one source, native outputs, and live confidence signals before anything leaves the system.
                </p>
                <div className="mt-6 grid gap-3">
                  {['LinkedIn version adjusted for executive summary', 'Dev.to version keeps code block formatting', 'Medium version expands narrative introduction'].map((line) => (
                    <div key={line} className="flex items-center gap-3 rounded-lg border border-white/10 bg-white/[0.04] px-4 py-3 text-sm text-stone-300">
                      <Check size={16} className="text-agave-300" />
                      {line}
                    </div>
                  ))}
                </div>
              </div>

              <div className="rounded-xl border border-gold-300/20 bg-gold-300/[0.055] p-5">
                <div className="mb-4 flex items-center gap-3 text-gold-200">
                  <Eye size={18} />
                  <span className="text-sm font-black uppercase tracking-[0.2em]">Live Preview</span>
                </div>
                <div className="space-y-3">
                  {platforms.slice(0, 4).map((platform, index) => (
                    <motion.div
                      key={platform.label}
                      className="rounded-xl border border-white/10 bg-black/35 p-4"
                      animate={{ borderColor: index === 1 ? ['rgba(180,157,92,0.2)', 'rgba(180,157,92,0.58)', 'rgba(180,157,92,0.2)'] : undefined }}
                      transition={{ duration: 3, repeat: Infinity }}
                    >
                      <div className="flex items-center justify-between">
                        <span className="font-bold text-stone-100">{platform.label}</span>
                        <span className="h-2 w-2 rounded-full bg-agave-300 shadow-[0_0_12px_rgba(141,167,121,0.85)]" />
                      </div>
                      <div className="mt-3 h-2 rounded-full bg-white/10">
                        <div className="h-full rounded-full bg-gradient-to-r from-agave-300 to-gold-200" style={{ width: `${62 + index * 9}%` }} />
                      </div>
                    </motion.div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </motion.div>
      </div>
    </section>
  );
}

function IntegrationsSection() {
  return (
    <section className="relative overflow-hidden bg-[#070706] px-6 py-28">
      <div className="container mx-auto">
        <div className="mb-14 flex flex-col justify-between gap-6 lg:flex-row lg:items-end">
          <div>
            <p className="text-sm font-black uppercase tracking-[0.35em] text-gold-200">Platform Integration</p>
            <h2 className="mt-4 text-4xl font-black text-stone-50 md:text-6xl">Every destination, visibly under control.</h2>
          </div>
          <p className="max-w-xl leading-7 text-stone-400">
            Status indicators, sync health, and hover states give the platform layer the feel of a precise instrument panel.
          </p>
        </div>

        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          {platforms.map((platform, index) => (
            <motion.article
              key={platform.label}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: index * 0.06 }}
              whileHover={{ y: -6 }}
              className="group rounded-2xl border border-white/10 bg-gradient-to-br from-white/[0.08] to-white/[0.02] p-6 shadow-[0_20px_70px_rgba(0,0,0,0.35)] backdrop-blur-xl transition hover:border-gold-300/35"
            >
              <div className="flex items-start justify-between">
                <div className="flex h-14 w-14 items-center justify-center rounded-xl border border-agave-300/25 bg-black/45 text-lg font-black text-stone-50">
                  {platform.mark}
                </div>
                <span className={`rounded-full border px-3 py-1 text-xs font-bold ${platform.status === 'Connected' ? 'border-agave-300/30 bg-agave-300/10 text-agave-100' : 'border-clay-200/30 bg-clay-200/10 text-clay-200'}`}>
                  {platform.status}
                </span>
              </div>
              <h3 className="mt-6 text-2xl font-black text-stone-50">{platform.label}</h3>
              <p className="mt-2 text-sm uppercase tracking-[0.2em] text-stone-500">{platform.metric}</p>
              <div className="mt-6 flex items-center gap-2 text-sm font-bold text-gold-200 opacity-0 transition group-hover:opacity-100">
                Inspect route <ChevronRight size={16} />
              </div>
            </motion.article>
          ))}
        </div>
      </div>
    </section>
  );
}

function AnalyticsSection() {
  return (
    <section className="relative overflow-hidden bg-black px-6 py-28">
      <div className="container mx-auto grid gap-8 lg:grid-cols-[0.72fr_1.28fr]">
        <div className="rounded-2xl border border-white/10 bg-white/[0.04] p-8 backdrop-blur-xl">
          <p className="text-sm font-black uppercase tracking-[0.35em] text-clay-200">Analytics & Insights</p>
          <h2 className="mt-4 text-4xl font-black text-stone-50">Signals that stay alive after publish.</h2>
          <p className="mt-5 leading-7 text-stone-400">
            Watch engagement, route health, and platform lift in a dashboard built for fast reads and confident decisions.
          </p>
          <div className="mt-8 grid grid-cols-2 gap-4">
            {[
              ['Total Reach', '127.8k'],
              ['Engagement', '+34%'],
              ['Route Health', '99.2%'],
              ['Time Saved', '18h'],
            ].map(([label, value]) => (
              <div key={label} className="rounded-xl border border-white/10 bg-black/45 p-4">
                <div className="text-2xl font-black text-gold-200">{value}</div>
                <div className="mt-1 text-xs font-bold uppercase tracking-[0.18em] text-stone-500">{label}</div>
              </div>
            ))}
          </div>
        </div>

        <div className="rounded-2xl border border-white/10 bg-gradient-to-br from-stone-900/95 to-black p-6 shadow-[0_35px_120px_rgba(0,0,0,0.48)]">
          <div className="mb-8 flex items-center justify-between">
            <div className="flex items-center gap-3 text-stone-100">
              <BarChart3 className="text-gold-200" />
              <span className="font-black uppercase tracking-[0.2em]">Distribution Lift</span>
            </div>
            <div className="flex items-center gap-2 rounded-full border border-agave-300/30 bg-agave-300/10 px-3 py-1 text-xs font-bold text-agave-100">
              <Radio size={14} />
              Live
            </div>
          </div>

          <div className="flex h-72 items-end gap-3 rounded-xl border border-white/10 bg-black/45 p-5">
            {chartBars.map((height, index) => (
              <motion.div
                key={index}
                className="relative flex flex-1 items-end"
                initial={{ height: 0 }}
                whileInView={{ height: `${height}%` }}
                viewport={{ once: true }}
                transition={{ duration: 0.9, delay: index * 0.08 }}
              >
                <div className="w-full rounded-t-lg bg-gradient-to-t from-agave-300 via-gold-200 to-stone-100 shadow-[0_0_24px_rgba(180,157,92,0.22)]" />
              </motion.div>
            ))}
          </div>

          <div className="mt-5 grid gap-4 md:grid-cols-3">
            {[
              [Gauge, 'Peak channel', 'LinkedIn'],
              [Database, 'Stored drafts', '248'],
              [LockKeyhole, 'Vault state', 'Encrypted'],
            ].map(([Icon, label, value]) => {
              const MetricIcon = Icon as typeof Gauge;
              return (
                <div key={label as string} className="rounded-xl border border-white/10 bg-white/[0.035] p-4">
                  <MetricIcon className="mb-3 text-agave-300" size={20} />
                  <div className="text-lg font-black text-stone-50">{value as string}</div>
                  <div className="text-xs uppercase tracking-[0.18em] text-stone-500">{label as string}</div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </section>
  );
}

function ValueSection() {
  return (
    <section className="relative overflow-hidden bg-[#050505] px-6 py-28">
      <div className="absolute inset-x-0 top-0 h-px bg-gradient-to-r from-transparent via-gold-200/40 to-transparent" />
      <div className="container mx-auto">
        <div className="mx-auto mb-14 max-w-3xl text-center">
          <p className="text-sm font-black uppercase tracking-[0.35em] text-agave-100">Trust / Value</p>
          <h2 className="mt-4 text-4xl font-black text-stone-50 md:text-6xl">Premium control without ceremony.</h2>
        </div>
        <div className="grid gap-6 md:grid-cols-3">
          {valueCards.map((card, index) => (
            <motion.article
              key={card.title}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: index * 0.1 }}
              className="rounded-2xl border border-white/10 bg-gradient-to-br from-white/[0.08] to-white/[0.02] p-8 text-center shadow-[0_22px_80px_rgba(0,0,0,0.4)]"
            >
              <div className="mx-auto mb-6 flex h-16 w-16 items-center justify-center rounded-xl border border-gold-300/25 bg-gold-300/10 text-gold-200">
                <card.icon size={28} />
              </div>
              <h3 className="text-2xl font-black text-stone-50">{card.title}</h3>
              <p className="mt-4 leading-7 text-stone-400">{card.copy}</p>
            </motion.article>
          ))}
        </div>
      </div>
    </section>
  );
}

export function Home() {
  return (
    <div className="min-h-screen overflow-hidden bg-black text-stone-100 selection:bg-gold-200 selection:text-black">
      <HeroSection />
      <WorkflowSection />
      <CreationPreview />
      <IntegrationsSection />
      <AnalyticsSection />
      <ValueSection />

      <footer className="border-t border-white/10 bg-black px-6 py-14">
        <div className="container mx-auto flex flex-col justify-between gap-6 md:flex-row md:items-center">
          <div>
            <div className="flex items-center gap-3 text-2xl font-black text-stone-50">
              <Sparkles className="text-gold-200" />
              Openflux
            </div>
            <p className="mt-2 text-sm text-stone-500">Built for the future of content distribution.</p>
          </div>
          <div className="text-xs font-bold uppercase tracking-[0.28em] text-stone-600">AI-powered publishing command center</div>
        </div>
      </footer>
    </div>
  );
}

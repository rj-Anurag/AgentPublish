import { useState } from 'react';
import { motion } from 'framer-motion';
import { ArrowRight, Cpu, GitBranch, Mail, Network, ShieldCheck } from 'lucide-react';
import { GlassCard } from '../components/ui/GlassCard';
import { api } from '../lib/api';
import { useAppStore } from '../store/useAppStore';
import { useNavigate } from 'react-router-dom';

export function Login() {
  const [email, setEmail] = useState('');
  const [code, setCode] = useState('');
  const [step, setStep] = useState<'email' | 'code'>('email');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const apiOrigin = ((import.meta.env.VITE_API_BASE_URL as string | undefined) ?? '').replace(/\/$/, '');

  const { initApp } = useAppStore();
  const navigate = useNavigate();

  const handleOAuthLogin = (provider: 'google' | 'github') => {
    const oauthBase = apiOrigin || window.location.origin;
    window.location.href = `${oauthBase}/oauth2/authorization/${provider}`;
  };

  const handleRequestOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await api.requestOtp(email);
      setStep('code');
    } catch (err: any) {
      setError(err.message || 'Failed to send verification code');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await api.verifyOtp(email, code);
      localStorage.setItem('openflux_token', response.token);
      await initApp();
      navigate('/dashboard');
    } catch (err: any) {
      setError(err.message || 'Invalid verification code');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-luxury-noise px-6 py-12">
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_50%_20%,rgba(180,157,92,0.16),transparent_26%),radial-gradient(circle_at_20%_75%,rgba(90,122,94,0.18),transparent_30%),linear-gradient(145deg,#030303,#11100d_48%,#050606)]" />

      <div className="relative z-10 grid w-full max-w-6xl items-center gap-10 lg:grid-cols-[1fr_460px]">
        <motion.div initial={{ opacity: 0, y: 24 }} animate={{ opacity: 1, y: 0 }} className="hidden lg:block">
          <div className="mb-8 inline-flex items-center gap-3 rounded-full border border-agave-300/25 bg-black/35 px-4 py-2 text-xs font-black uppercase tracking-[0.28em] text-agave-100 backdrop-blur-xl">
            <span className="h-2 w-2 rounded-full bg-agave-300 shadow-[0_0_14px_rgba(141,167,121,0.9)]" />
            Passwordless creator command
          </div>
          <h1 className="max-w-2xl text-6xl font-black leading-[0.95] tracking-tight text-stone-50">Step into the publishing core.</h1>
          <p className="mt-6 max-w-xl text-lg leading-8 text-stone-400">
            Verify your email with a time-limited one-time code, or continue with OAuth. Same email, same account.
          </p>
          <div className="mt-10 grid max-w-xl grid-cols-3 gap-4">
            {[[Network, '8 routes'], [ShieldCheck, 'OTP secure'], [Cpu, 'AI ready']].map(([Icon, label]) => {
              const MetricIcon = Icon as typeof Network;
              return (
                <div key={label as string} className="rounded-2xl border border-white/10 bg-white/[0.045] p-5 text-center backdrop-blur-xl">
                  <MetricIcon className="mx-auto mb-3 text-gold-200" size={24} />
                  <div className="text-xs font-black uppercase tracking-[0.2em] text-stone-400">{label as string}</div>
                </div>
              );
            })}
          </div>
        </motion.div>

        <motion.div initial={{ opacity: 0, y: 22 }} animate={{ opacity: 1, y: 0 }} className="w-full">
          <div className="mb-8 text-center">
            <div className="mb-5 inline-flex h-16 w-16 items-center justify-center rounded-2xl border border-gold-300/30 bg-gold-300/10 text-gold-200 shadow-[0_0_34px_rgba(180,157,92,0.25)]">
              <Cpu size={32} />
            </div>
            <h1 className="text-4xl font-black tracking-tight text-stone-50">Welcome back.</h1>
            <p className="mt-2 text-stone-500">{step === 'email' ? 'Enter your email to receive a verification code.' : 'Enter the 6-digit code from your email or server log.'}</p>
          </div>

          <GlassCard className="border-gold-300/15 bg-black/35 p-8">
            <form onSubmit={step === 'email' ? handleRequestOtp : handleVerifyOtp} className="space-y-4">
              <div className="space-y-2">
                <label className="ml-1 text-xs font-black uppercase tracking-[0.22em] text-stone-500">Email Address</label>
                <div className="relative">
                  <Mail className="absolute left-4 top-1/2 -translate-y-1/2 text-stone-600" size={18} />
                  <input type="email" placeholder="name@example.com" value={email} onChange={(e) => setEmail(e.target.value)} disabled={step === 'code'} className="glass-input w-full py-3 pl-12 pr-4 disabled:opacity-60" required />
                </div>
              </div>

              {step === 'code' && (
                <div className="space-y-2">
                  <label className="ml-1 text-xs font-black uppercase tracking-[0.22em] text-stone-500">Verification Code</label>
                  <input inputMode="numeric" maxLength={6} placeholder="123456" value={code} onChange={(e) => setCode(e.target.value)} className="glass-input w-full py-3 text-center text-2xl font-black tracking-[0.35em]" required />
                </div>
              )}

              {error && <p className="ml-1 text-sm font-medium text-clay-100">{error}</p>}

              <button type="submit" disabled={loading} className="gold-shimmer group relative flex w-full items-center justify-center gap-2 overflow-hidden rounded-xl border border-gold-200/60 bg-gold-300 py-4 text-lg font-black text-black transition-all hover:scale-[1.015] active:scale-95 disabled:cursor-not-allowed disabled:opacity-60">
                <span className="relative z-10 flex items-center gap-2">
                  {loading ? 'Processing...' : step === 'email' ? 'Send Code' : 'Verify & Enter'}
                  {!loading && <ArrowRight size={20} className="transition-transform group-hover:translate-x-1" />}
                </span>
              </button>
            </form>

            {step === 'code' && (
              <button onClick={() => setStep('email')} className="mt-4 w-full text-sm font-medium text-stone-500 hover:text-gold-200">
                Use a different email
              </button>
            )}

            <div className="relative my-8">
              <div className="absolute inset-0 flex items-center"><div className="w-full border-t border-white/10" /></div>
              <div className="relative flex justify-center text-xs uppercase">
                <span className="bg-[#0a0908] px-3 font-black tracking-[0.22em] text-stone-600">Or continue with</span>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <button onClick={() => handleOAuthLogin('github')} className="flex items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/[0.05] py-3 font-bold text-stone-100 transition hover:border-gold-300/35 hover:bg-gold-300/10">
                <GitBranch size={18} />
                GitHub
              </button>
              <button onClick={() => handleOAuthLogin('google')} className="flex items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/[0.05] py-3 font-bold text-stone-100 transition hover:border-agave-300/35 hover:bg-agave-300/10">
                <Network size={18} className="text-agave-300" />
                Google
              </button>
            </div>
          </GlassCard>
        </motion.div>
      </div>
    </div>
  );
}

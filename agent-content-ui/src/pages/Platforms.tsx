import { useState } from 'react';
import { AnimatedLayout } from '../components/layout/AnimatedLayout';
import { GlassCard } from '../components/ui/GlassCard';
import { NeonButton } from '../components/ui/NeonButton';
import { CredentialModal } from '../components/ui/CredentialModal';
import { useAppStore } from '../store/useAppStore';
import type { PlatformType } from '../store/useAppStore';
import { api } from '../lib/api';
import { platformsInfo } from '../lib/platforms';
import { Cable, CheckCircle2, HelpCircle, Radio } from 'lucide-react';

export function Platforms() {
  const { connectedPlatforms, connectPlatform, disconnectPlatform } = useAppStore();
  const [loadingMap, setLoadingMap] = useState<Record<string, boolean>>({});
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedPlatform, setSelectedPlatform] = useState<typeof platformsInfo[0] | null>(null);
  const [guidePlatform, setGuidePlatform] = useState<typeof platformsInfo[0] | null>(null);

  const handleToggle = async (platform: PlatformType) => {
    if (connectedPlatforms.includes(platform)) {
      setLoadingMap({ ...loadingMap, [platform]: true });
      try {
        await api.deleteCredential(platform);
        disconnectPlatform(platform);
      } catch (e) {
        console.error(e);
        alert('Failed to disconnect');
      } finally {
        setLoadingMap({ ...loadingMap, [platform]: false });
      }
    } else {
      const info = platformsInfo.find((p) => p.id === platform);
      if (info) {
        setSelectedPlatform(info);
        setIsModalOpen(true);
      }
    }
  };

  const handleModalSubmit = async (
    apiKey?: string,
    accessToken?: string,
    publicationId?: string,
    extra: Record<string, string> = {}
  ) => {
    if (!selectedPlatform) return;
    await api.storeCredential(selectedPlatform.id, apiKey, accessToken, publicationId, extra);
    connectPlatform(selectedPlatform.id);
  };

  return (
    <AnimatedLayout>
      <div className="mb-8 flex flex-col justify-between gap-6 lg:flex-row lg:items-end">
        <div>
          <p className="text-xs font-black uppercase tracking-[0.32em] text-agave-100">Platform Integration</p>
          <h1 className="mt-3 text-5xl font-black tracking-tight text-stone-50">Connected Platforms</h1>
          <p className="mt-2 max-w-2xl text-stone-500">Manage the distribution mesh, credentials, and publishing routes from one premium control layer.</p>
        </div>
        <div className="rounded-2xl border border-gold-300/20 bg-gold-300/10 px-5 py-4 text-gold-200">
          <div className="text-3xl font-black">{connectedPlatforms.length}/{platformsInfo.length}</div>
          <div className="text-xs font-bold uppercase tracking-[0.18em]">routes connected</div>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-4">
        {platformsInfo.map((p) => {
          const isConnected = connectedPlatforms.includes(p.id);
          return (
            <GlassCard key={p.id} className="group flex h-full flex-col overflow-hidden">
              <div className="mb-5 flex items-start justify-between">
                <div className="flex h-14 w-14 items-center justify-center rounded-xl border border-white/10 bg-black/40 text-lg font-black text-stone-50 shadow-[0_0_30px_rgba(0,0,0,0.28)]">
                  {p.mark}
                </div>
                <div className={`flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-bold ${
                  isConnected ? 'border-agave-300/30 bg-agave-300/10 text-agave-100' : 'border-white/10 bg-white/[0.045] text-stone-500'
                }`}>
                  {isConnected ? <CheckCircle2 size={13} /> : <Radio size={13} />}
                  {isConnected ? 'Connected' : 'Not Connected'}
                </div>
              </div>
              <h3 className="text-2xl font-black text-stone-50">{p.name}</h3>
              <p className="mt-1 text-xs font-black uppercase tracking-[0.2em] text-gold-200">{p.type}</p>
              <p className="mb-6 mt-4 flex-1 text-sm leading-6 text-stone-400">{p.desc}</p>
              <div className="mb-4 rounded-xl border border-agave-300/20 bg-agave-300/10 p-3 text-xs leading-5 text-stone-300">
                Your credentials are securely stored and encrypted.
              </div>

              <div className="mt-auto border-t border-white/10 pt-4">
                <button onClick={() => setGuidePlatform(p)} className="mb-3 flex w-full items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/[0.04] px-4 py-2 text-sm font-bold text-stone-300 hover:border-gold-300/30 hover:text-gold-200">
                  <HelpCircle size={16} />
                  How to connect
                </button>
                <NeonButton
                  variant={isConnected ? 'clay' : 'agave'}
                  className="w-full"
                  isLoading={loadingMap[p.id]}
                  onClick={() => handleToggle(p.id)}
                >
                  <Cable size={16} />
                  {isConnected ? 'Disconnect' : 'Connect'}
                </NeonButton>
              </div>
            </GlassCard>
          );
        })}
      </div>

      {selectedPlatform && (
        <CredentialModal
          isOpen={isModalOpen}
          onClose={() => setIsModalOpen(false)}
          platform={selectedPlatform.id}
          platformName={selectedPlatform.name}
          type={selectedPlatform.type}
          onSubmit={handleModalSubmit}
        />
      )}
      {guidePlatform && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 px-4 backdrop-blur-sm" onClick={() => setGuidePlatform(null)}>
          <GlassCard className="max-w-lg border-gold-300/20 bg-[#080706]/95" onClick={(e) => e.stopPropagation()}>
            <h2 className="text-2xl font-black text-stone-50">Connect {guidePlatform.name}</h2>
            <p className="mt-2 text-sm text-stone-500">{guidePlatform.type} setup</p>
            <ol className="mt-6 space-y-3">
              {guidePlatform.guide.map((step, index) => (
                <li key={step} className="flex gap-3 rounded-xl border border-white/10 bg-white/[0.04] p-3 text-sm text-stone-300">
                  <span className="font-black text-gold-200">0{index + 1}</span>
                  {step}
                </li>
              ))}
            </ol>
            {guidePlatform.docsUrl && (
              <a href={guidePlatform.docsUrl} target="_blank" rel="noreferrer" className="mt-5 inline-flex text-sm font-bold text-gold-200 hover:text-gold-100">
                Open official docs
              </a>
            )}
          </GlassCard>
        </div>
      )}
    </AnimatedLayout>
  );
}

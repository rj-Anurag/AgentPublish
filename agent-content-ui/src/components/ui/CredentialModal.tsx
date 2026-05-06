import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { GlassCard } from './GlassCard';
import { NeonButton } from './NeonButton';
import { KeyRound, X } from 'lucide-react';
import type { PlatformType } from '../../store/useAppStore';

interface CredentialModalProps {
  isOpen: boolean;
  onClose: () => void;
  platform: PlatformType;
  platformName: string;
  type: string;
  onSubmit: (apiKey?: string, accessToken?: string, publicationId?: string, extra?: Record<string, string>) => Promise<void>;
}

type FieldConfig = {
  key: string;
  label: string;
  placeholder: string;
  kind?: 'password' | 'text' | 'url';
  required?: boolean;
};

const extraFieldsByPlatform: Partial<Record<PlatformType, FieldConfig[]>> = {
  HASHNODE: [{ key: 'publicationId', label: 'Publication ID', placeholder: 'e.g. 64b2d9...', required: true }],
  MEDIUM: [{ key: 'publicationId', label: 'Publication ID (optional)', placeholder: 'Only needed for Medium publications' }],
  SUBSTACK: [
    { key: 'webhookUrl', label: 'Automation Webhook URL', placeholder: 'https://hooks.zapier.com/...', kind: 'url', required: true },
    { key: 'publicationUrl', label: 'Publication URL', placeholder: 'https://yourpublication.substack.com', kind: 'url' },
  ],
  WORDPRESS: [
    { key: 'siteUrl', label: 'Site URL', placeholder: 'https://example.com', kind: 'url', required: true },
    { key: 'username', label: 'Username', placeholder: 'wp-admin-user', required: true },
  ],
  GHOST: [
    { key: 'siteUrl', label: 'Ghost Site URL', placeholder: 'https://example.ghost.io', kind: 'url', required: true },
  ],
};

function primaryCredentialLabel(platform: PlatformType, type: string) {
  if (platform === 'WORDPRESS') return 'Application Password';
  if (platform === 'GHOST') return 'Admin API Key';
  if (type === 'OAuth 2.0') return 'Access Token';
  if (type === 'Webhook') return 'Shared Secret (optional)';
  return 'API Key / Personal Access Token';
}

export function CredentialModal({ isOpen, onClose, platform, platformName, type, onSubmit }: CredentialModalProps) {
  const [primarySecret, setPrimarySecret] = useState('');
  const [extraValues, setExtraValues] = useState<Record<string, string>>({});
  const [isLoading, setIsLoading] = useState(false);

  const fields = extraFieldsByPlatform[platform] ?? [];
  const usesAccessToken = type === 'OAuth 2.0';
  const primaryRequired = type !== 'Webhook';

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      const publicationId = extraValues.publicationId;
      const extra = { ...extraValues };
      delete extra.publicationId;

      await onSubmit(
        usesAccessToken ? undefined : primarySecret,
        usesAccessToken ? primarySecret : undefined,
        publicationId,
        extra
      );
      onClose();
      setPrimarySecret('');
      setExtraValues({});
    } catch (e) {
      console.error(e);
      const message = e instanceof Error ? e.message : '';
      if (message.toLowerCase().includes('failed to fetch')) {
        alert('Failed to connect. Ensure your backend is running and reachable.');
      } else {
        alert(message || 'Failed to connect platform.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <AnimatePresence>
      {isOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center px-4">
          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} exit={{ opacity: 0 }} className="absolute inset-0 bg-black/80 backdrop-blur-sm" onClick={onClose} />
          <motion.div initial={{ opacity: 0, scale: 0.94, y: 20 }} animate={{ opacity: 1, scale: 1, y: 0 }} exit={{ opacity: 0, scale: 0.94, y: 20 }} className="relative z-10 w-full max-w-lg">
            <GlassCard className="relative border-gold-300/15 bg-[#080706]/95 p-7">
              <button onClick={onClose} className="absolute right-4 top-4 rounded-lg p-2 text-stone-500 transition-colors hover:bg-white/10 hover:text-gold-200">
                <X size={20} />
              </button>

              <div className="mb-6 flex items-center gap-4">
                <div className="flex h-14 w-14 items-center justify-center rounded-xl border border-gold-300/25 bg-gold-300/10 text-gold-200">
                  <KeyRound size={24} />
                </div>
                <div>
                  <h2 className="text-2xl font-black text-stone-50">Connect {platformName}</h2>
                  <p className="text-sm text-stone-500">{type} credential route</p>
                </div>
              </div>

              <div className="mb-6 rounded-xl border border-agave-300/20 bg-agave-300/10 p-4 text-sm leading-6 text-stone-300">
                Credentials are encrypted before storage. Substack uses a webhook bridge because Substack does not expose a stable official public publishing API.
              </div>

              <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                  <label className="mb-1 block text-sm font-bold text-stone-400">{primaryCredentialLabel(platform, type)}</label>
                  <input
                    type="password"
                    required={primaryRequired}
                    value={primarySecret}
                    onChange={(e) => setPrimarySecret(e.target.value)}
                    className="glass-input w-full"
                    placeholder={primaryRequired ? 'Enter secret...' : 'Optional signing secret...'}
                  />
                </div>

                {fields.map((field) => (
                  <div key={field.key}>
                    <label className="mb-1 block text-sm font-bold text-stone-400">{field.label}</label>
                    <input
                      type={field.kind ?? 'text'}
                      required={field.required}
                      value={extraValues[field.key] ?? ''}
                      onChange={(e) => setExtraValues({ ...extraValues, [field.key]: e.target.value })}
                      className="glass-input w-full"
                      placeholder={field.placeholder}
                    />
                  </div>
                ))}

                <div className="flex justify-end gap-3 pt-4">
                  <button type="button" onClick={onClose} className="px-4 py-2 text-sm text-stone-500 hover:text-stone-100">
                    Cancel
                  </button>
                  <NeonButton type="submit" isLoading={isLoading} variant="gold">
                    Connect
                  </NeonButton>
                </div>
              </form>
            </GlassCard>
          </motion.div>
        </div>
      )}
    </AnimatePresence>
  );
}

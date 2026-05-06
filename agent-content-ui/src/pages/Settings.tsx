import { useEffect, useMemo, useState } from 'react';
import { AnimatedLayout } from '../components/layout/AnimatedLayout';
import { GlassCard } from '../components/ui/GlassCard';
import { NeonButton } from '../components/ui/NeonButton';
import { ImagePlus, LockKeyhole } from 'lucide-react';
import { api, resolveMediaUrl } from '../lib/api';
import { useAppStore } from '../store/useAppStore';

export function Settings() {
  const { user, setUser } = useAppStore();

  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [originalEmail, setOriginalEmail] = useState('');
  const [pictureUrl, setPictureUrl] = useState('');
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [otpCode, setOtpCode] = useState('');
  const [pendingEmail, setPendingEmail] = useState('');
  const [otpSent, setOtpSent] = useState(false);

  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [confirmingEmail, setConfirmingEmail] = useState(false);
  const [error, setError] = useState('');
  const [status, setStatus] = useState('');

  useEffect(() => {
    const hydrate = async () => {
      setLoading(true);
      try {
        const profile = user ?? await api.getProfile();
        setUser(profile);
        setName(profile.name ?? '');
        setEmail(profile.email ?? '');
        setOriginalEmail(profile.email ?? '');
        setPictureUrl(profile.picture ?? '');
      } catch (e: any) {
        setError(e?.message || 'Failed to load profile');
      } finally {
        setLoading(false);
      }
    };

    hydrate();
  }, [setUser, user]);

  const avatarPreview = useMemo(() => {
    if (selectedFile) return URL.createObjectURL(selectedFile);
    return resolveMediaUrl(pictureUrl);
  }, [pictureUrl, selectedFile]);

  useEffect(() => {
    return () => {
      if (selectedFile && avatarPreview.startsWith('blob:')) {
        URL.revokeObjectURL(avatarPreview);
      }
    };
  }, [avatarPreview, selectedFile]);

  const handleSave = async () => {
    setSaving(true);
    setError('');
    setStatus('');

    try {
      let uploadedPictureUrl = pictureUrl;
      if (selectedFile) {
        const upload = await api.uploadImage(selectedFile);
        uploadedPictureUrl = upload.url;
      }

      const updatedProfile = await api.updateProfile(name, uploadedPictureUrl || undefined);
      setUser(updatedProfile);
      setPictureUrl(updatedProfile.picture ?? uploadedPictureUrl);
      setSelectedFile(null);

      const changedEmail = email.trim().toLowerCase() !== originalEmail.trim().toLowerCase();
      if (changedEmail) {
        await api.requestOtp(email.trim().toLowerCase());
        setPendingEmail(email.trim().toLowerCase());
        setOtpSent(true);
        setStatus('Profile saved. OTP sent to your new email. Enter it below to finalize email change.');
      } else {
        setStatus('Profile updated successfully.');
      }
    } catch (e: any) {
      setError(e?.message || 'Failed to save settings');
    } finally {
      setSaving(false);
    }
  };

  const handleConfirmEmailChange = async () => {
    setConfirmingEmail(true);
    setError('');
    setStatus('');

    try {
      const result = await api.confirmEmailChange(pendingEmail, otpCode.trim());
      if (result?.token) {
        localStorage.setItem('openflux_token', result.token);
      }

      const refreshedProfile = await api.getProfile();
      setUser(refreshedProfile);
      setEmail(refreshedProfile.email ?? pendingEmail);
      setOriginalEmail(refreshedProfile.email ?? pendingEmail);
      setOtpCode('');
      setOtpSent(false);
      setPendingEmail('');
      setStatus('Email updated successfully.');
    } catch (e: any) {
      setError(e?.message || 'Failed to verify OTP');
    } finally {
      setConfirmingEmail(false);
    }
  };

  return (
    <AnimatedLayout>
      <div className="mb-8">
        <p className="text-xs font-black uppercase tracking-[0.32em] text-agave-100">System Settings</p>
        <h1 className="mt-3 text-5xl font-black tracking-tight text-stone-50">Settings</h1>
        <p className="mt-2 text-stone-500">Manage your profile and application preferences.</p>
      </div>

      <div className="max-w-3xl space-y-6">
        {loading && <div className="rounded-xl border border-white/10 bg-black/30 p-4 text-stone-400">Loading profile...</div>}
        {error && <div className="rounded-xl border border-clay-200/30 bg-clay-200/10 p-4 text-clay-100">{error}</div>}
        {status && <div className="rounded-xl border border-agave-300/30 bg-agave-300/10 p-4 text-agave-100">{status}</div>}

        <GlassCard>
          <div className="mb-5 flex items-center gap-3">
            <LockKeyhole className="text-gold-200" />
            <h2 className="text-xl font-black text-stone-50">Profile</h2>
          </div>
          <div className="space-y-4">
            <div className="flex items-center gap-4">
              <div className="flex h-16 w-16 items-center justify-center overflow-hidden rounded-full border border-white/10 bg-white/[0.05]">
                {avatarPreview ? (
                  <img src={avatarPreview} alt="Profile" className="h-full w-full object-cover" />
                ) : (
                  <span className="text-lg font-black text-stone-300">{(name || user?.name || 'U').charAt(0).toUpperCase()}</span>
                )}
              </div>
              <label className="inline-flex cursor-pointer items-center gap-2 rounded-xl border border-white/10 bg-white/[0.05] px-4 py-2 text-sm font-bold text-stone-200 hover:border-gold-300/30 hover:text-gold-200">
                <ImagePlus size={16} />
                Upload profile picture
                <input
                  type="file"
                  accept="image/*"
                  className="hidden"
                  onChange={(e) => setSelectedFile(e.target.files?.[0] ?? null)}
                />
              </label>
            </div>

            <div>
              <label className="mb-1 block text-sm font-bold text-stone-400">Display Name</label>
              <input type="text" className="glass-input w-full" value={name} onChange={(e) => setName(e.target.value)} />
            </div>
            <div>
              <label className="mb-1 block text-sm font-bold text-stone-400">Email Address</label>
              <input type="email" className="glass-input w-full" value={email} onChange={(e) => setEmail(e.target.value)} />
              <p className="mt-1 text-xs text-stone-500">If you change email, an OTP will be sent to the new address for confirmation.</p>
            </div>
            <div className="pt-2">
              <NeonButton variant="gold" isLoading={saving} onClick={handleSave}>Save Changes</NeonButton>
            </div>

            {otpSent && (
              <div className="rounded-xl border border-agave-300/30 bg-agave-300/10 p-4">
                <p className="mb-3 text-sm text-agave-100">Enter OTP sent to {pendingEmail}</p>
                <div className="flex flex-col gap-3 sm:flex-row">
                  <input
                    type="text"
                    inputMode="numeric"
                    maxLength={6}
                    className="glass-input w-full"
                    placeholder="6-digit OTP"
                    value={otpCode}
                    onChange={(e) => setOtpCode(e.target.value)}
                  />
                  <NeonButton variant="agave" isLoading={confirmingEmail} onClick={handleConfirmEmailChange}>
                    Verify & Update Email
                  </NeonButton>
                </div>
              </div>
            )}

            <div className="rounded-xl border border-white/10 bg-black/30 p-3 text-xs text-stone-500">
              Provider: {user?.email ? 'Active account' : 'Unknown'}
            </div>
          </div>
        </GlassCard>

      </div>
    </AnimatedLayout>
  );
}

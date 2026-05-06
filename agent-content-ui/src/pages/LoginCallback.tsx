import { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAppStore } from '../store/useAppStore';

export function LoginCallback() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { initApp } = useAppStore();

  useEffect(() => {
    const token = searchParams.get('token');
    if (token) {
      localStorage.setItem('openflux_token', token);
      initApp().then(() => {
        navigate('/dashboard');
      }).catch(() => {
        navigate('/login');
      });
    } else {
      navigate('/login');
    }
  }, [searchParams, navigate, initApp]);

  return (
    <div className="flex min-h-screen items-center justify-center bg-[radial-gradient(circle_at_50%_25%,rgba(180,157,92,0.16),transparent_28%),#030303]">
      <div className="flex flex-col items-center gap-4">
        <div className="h-12 w-12 animate-spin rounded-full border-4 border-gold-200 border-t-transparent"></div>
        <p className="font-medium text-stone-500">Finalizing your session...</p>
      </div>
    </div>
  );
}

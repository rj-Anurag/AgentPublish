import React, { useEffect, useRef } from 'react';
import { Routes, Route, useLocation, Navigate } from 'react-router-dom';
import { AnimatePresence } from 'framer-motion';
import { Sidebar } from './components/layout/Sidebar';
import { Topbar } from './components/layout/Topbar';
import { useAppStore } from './store/useAppStore';

// Pages
import { Dashboard } from './pages/Dashboard';
import { CreatePost } from './pages/CreatePost';
import { Platforms } from './pages/Platforms';
import { Analytics } from './pages/Analytics';
import { Settings } from './pages/Settings';
import { Home } from './pages/Home';
import { Login } from './pages/Login';
import { LoginCallback } from './pages/LoginCallback';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, authChecked } = useAppStore();

  if (!authChecked) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#030303]">
        <div className="h-10 w-10 animate-spin rounded-full border-4 border-gold-200 border-t-transparent" />
      </div>
    );
  }
  
  if (!isAuthenticated) {
    return <Navigate to="/" replace />;
  }
  
  return <>{children}</>;
}

export default function App() {
  const location = useLocation();
  const { initApp, isAuthenticated, authChecked, fetchDashboard } = useAppStore();
  const hasBootstrappedRef = useRef(false);

  useEffect(() => {
    if (hasBootstrappedRef.current) return;
    hasBootstrappedRef.current = true;
    initApp();
  }, [initApp]);

  useEffect(() => {
    if (!authChecked || !isAuthenticated) return;

    fetchDashboard({ silent: true });
    const intervalId = window.setInterval(() => {
      fetchDashboard({ silent: true });
    }, 30000);

    return () => window.clearInterval(intervalId);
  }, [authChecked, isAuthenticated, fetchDashboard]);



  return (
    <div className="bg-background min-h-screen">
      <AnimatePresence mode="wait">
        <Routes location={location} key={location.pathname}>
          <Route path="/" element={<Home />} />
          <Route
            path="/login"
            element={authChecked && isAuthenticated ? <Navigate to="/dashboard" replace /> : <Login />}
          />
          <Route path="/login/callback" element={<LoginCallback />} />
          <Route path="/*" element={
            <ProtectedRoute>
              <div className="relative flex h-screen overflow-hidden bg-[#030303]">
                <div className="absolute inset-0 bg-[radial-gradient(circle_at_22%_8%,rgba(180,157,92,0.12),transparent_28%),radial-gradient(circle_at_80%_12%,rgba(90,122,94,0.16),transparent_30%),linear-gradient(140deg,#030303_0%,#11100d_46%,#050606_100%)]" />
                <div className="absolute inset-0 opacity-[0.16] [background-image:repeating-linear-gradient(96deg,rgba(255,255,255,0.06)_0_1px,transparent_1px_34px),repeating-linear-gradient(0deg,rgba(255,255,255,0.035)_0_1px,transparent_1px_34px)]" />

                <Sidebar />
                <div className="flex-1 flex flex-col h-screen overflow-hidden relative z-10">
                  <Topbar />
                  <main className="flex-1 overflow-y-auto hide-scrollbar scroll-smooth">
                    <Routes>
                      <Route path="/dashboard" element={<Dashboard />} />
                      <Route path="/create" element={<CreatePost />} />
                      <Route path="/platforms" element={<Platforms />} />
                      <Route path="/analytics" element={<Analytics />} />
                      <Route path="/settings" element={<Settings />} />
                    </Routes>
                  </main>
                </div>
              </div>
            </ProtectedRoute>
          } />
        </Routes>
      </AnimatePresence>
    </div>
  );
}

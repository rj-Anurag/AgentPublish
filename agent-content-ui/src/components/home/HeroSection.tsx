import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { FloatingPlatform } from './FloatingPlatform';
import { 
  Users, 
  Globe, 
  Hash, 
  Send, 
  Layers,
  MessageSquare,
  Zap,
  ArrowRight,
  Plus
} from 'lucide-react';
import { NeonButton } from '../ui/NeonButton';
import { useNavigate } from 'react-router-dom';

export function HeroSection() {
  const navigate = useNavigate();
  const [isPublishing, setIsPublishing] = useState(false);

  const platforms = [
    { icon: Users, name: 'LinkedIn', initialX: 25, initialY: 20, color: 'text-blue-400', delay: 0.2, orbitRadius: 30, orbitSpeed: 12 },
    { icon: Globe, name: 'X / Twitter', initialX: 75, initialY: 15, color: 'text-gray-200', delay: 0.4, orbitRadius: 25, orbitSpeed: 15 },
    { icon: Hash, name: 'Hashnode', initialX: 15, initialY: 70, color: 'text-blue-500', delay: 0.6, orbitRadius: 35, orbitSpeed: 18 },
    { icon: Send, name: 'Dev.to', initialX: 85, initialY: 65, color: 'text-gray-100', delay: 0.8, orbitRadius: 20, orbitSpeed: 10 },
    { icon: Layers, name: 'Medium', initialX: 30, initialY: 85, color: 'text-white', delay: 1.0, orbitRadius: 40, orbitSpeed: 20 },
    { icon: MessageSquare, name: 'Substack', initialX: 70, initialY: 80, color: 'text-orange-400', delay: 1.2, orbitRadius: 30, orbitSpeed: 14 },
  ];

  const handlePublishDemo = () => {
    setIsPublishing(true);
    setTimeout(() => setIsPublishing(false), 2000);
  };

  return (
    <section className="relative min-h-screen flex flex-col items-center justify-center pt-20 overflow-hidden bg-black">
      {/* Background Deep Gradients */}
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-neon-blue/5 rounded-full blur-[120px] pointer-events-none" />
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] bg-neon-purple/5 rounded-full blur-[100px] pointer-events-none" />

      {/* Floating Platforms Grid */}
      <div className="absolute inset-0 z-0">
        {platforms.map((p, i) => (
          <FloatingPlatform key={i} {...p} />
        ))}
      </div>

      {/* Central Core Node */}
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 z-0">
        <motion.div
          animate={{ 
            scale: isPublishing ? [1, 1.2, 1] : 1,
            boxShadow: isPublishing 
              ? ["0 0 20px rgba(59, 130, 246, 0.2)", "0 0 60px rgba(59, 130, 246, 0.6)", "0 0 20px rgba(59, 130, 246, 0.2)"]
              : "0 0 20px rgba(59, 130, 246, 0.1)"
          }}
          transition={{ duration: 0.5 }}
          className="w-32 h-32 rounded-full bg-white/5 border border-white/10 flex items-center justify-center backdrop-blur-xl relative"
        >
          <Zap className={`transition-colors duration-500 ${isPublishing ? 'text-neon-blue' : 'text-gray-600'}`} size={40} />
          
          {/* Pulse Rings */}
          <div className="absolute inset-0 rounded-full border border-neon-blue/20 animate-ping opacity-20" />
          
          {/* Outbound Lines during publish */}
          <AnimatePresence>
            {isPublishing && platforms.map((_, i) => (
              <motion.div
                key={i}
                initial={{ scaleX: 0, opacity: 0 }}
                animate={{ scaleX: 1, opacity: 1 }}
                exit={{ opacity: 0 }}
                style={{ 
                  position: 'absolute',
                  width: '300px',
                  height: '1px',
                  background: 'linear-gradient(90deg, #3b82f6 0%, transparent 100%)',
                  transformOrigin: 'left',
                  rotate: `${i * (360 / platforms.length)}deg`,
                  left: '50%'
                }}
              />
            ))}
          </AnimatePresence>
        </motion.div>
      </div>

      <div className="container mx-auto px-6 relative z-10 text-center">
        <motion.div
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8 }}
        >
          <motion.div 
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-white/5 border border-white/5 text-xs font-bold uppercase tracking-widest text-gray-500 mb-10"
          >
            <span className="w-2 h-2 rounded-full bg-neon-blue animate-pulse shadow-[0_0_8px_#3b82f6]" />
            Living Content Engine
          </motion.div>

          <h1 className="text-7xl md:text-9xl font-black mb-8 leading-none tracking-tighter text-white">
            Write Once.<br />
            <span className="bg-gradient-to-b from-white to-gray-600 bg-clip-text text-transparent">
              Publish Everywhere.
            </span>
          </h1>

          <p className="text-xl md:text-2xl text-gray-400 max-w-2xl mx-auto mb-14 leading-relaxed font-medium">
            Automate your content distribution across all major platforms in seconds.
          </p>

          <div className="flex flex-col md:flex-row items-center justify-center gap-8">
            <NeonButton 
              variant="blue" 
              className="px-12 py-7 text-xl group relative overflow-hidden"
              onClick={() => navigate('/dashboard')}
            >
              <span className="relative z-10 flex items-center gap-3">
                Start Writing
                <ArrowRight size={22} className="transition-transform group-hover:translate-x-1" />
              </span>
            </NeonButton>
            
            <NeonButton 
              variant="gray"
              className="px-12 py-7 text-xl bg-white/5 border-white/10 hover:bg-white/10"
              onClick={handlePublishDemo}
            >
              <Plus size={22} />
              Connect Platforms
            </NeonButton>
          </div>
        </motion.div>
      </div>
    </section>
  );
}

import { useEffect } from 'react';
import { motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import type { LucideIcon } from 'lucide-react';

interface FloatingPlatformProps {
  icon: LucideIcon;
  name: string;
  delay?: number;
  initialX: number;
  initialY: number;
  color?: string;
  orbitRadius?: number;
  orbitSpeed?: number;
}

export function FloatingPlatform({ 
  icon: Icon, 
  name, 
  delay = 0, 
  initialX, 
  initialY, 
  color = "text-white",
  orbitRadius = 40,
  orbitSpeed = 10
}: FloatingPlatformProps) {
  const mouseX = useMotionValue(0);
  const mouseY = useMotionValue(0);

  // Smooth mouse tracking
  const springConfig = { damping: 25, stiffness: 150 };
  const smoothMouseX = useSpring(mouseX, springConfig);
  const smoothMouseY = useSpring(mouseY, springConfig);

  // Parallax shift based on mouse position
  const shiftX = useTransform(smoothMouseX, [-500, 500], [-orbitRadius, orbitRadius]);
  const shiftY = useTransform(smoothMouseY, [-500, 500], [-orbitRadius, orbitRadius]);

  useEffect(() => {
    const handleMouseMove = (e: MouseEvent) => {
      const { clientX, clientY } = e;
      const moveX = clientX - window.innerWidth / 2;
      const moveY = clientY - window.innerHeight / 2;
      mouseX.set(moveX);
      mouseY.set(moveY);
    };

    window.addEventListener('mousemove', handleMouseMove);
    return () => window.removeEventListener('mousemove', handleMouseMove);
  }, [mouseX, mouseY]);

  return (
    <motion.div
      initial={{ opacity: 0, scale: 0 }}
      animate={{ 
        opacity: 0.6, 
        scale: 1,
      }}
      transition={{ 
        opacity: { duration: 1, delay },
        scale: { duration: 1, delay },
      }}
      style={{ 
        left: `${initialX}%`, 
        top: `${initialY}%`,
        x: shiftX,
        y: shiftY,
      }}
      className="absolute group pointer-events-auto"
    >
      {/* Orbiting Wrapper */}
      <motion.div
        animate={{
          x: [0, orbitRadius, 0, -orbitRadius, 0],
          y: [0, -orbitRadius, 0, orbitRadius, 0],
        }}
        transition={{
          duration: orbitSpeed,
          repeat: Infinity,
          ease: "linear"
        }}
        className="relative flex flex-col items-center"
      >
        <motion.div 
          whileHover={{ 
            scale: 1.2, 
            opacity: 1,
            filter: "drop-shadow(0 0 20px currentColor)"
          }}
          className={`p-4 rounded-2xl bg-white/5 border border-white/10 backdrop-blur-md shadow-2xl transition-all duration-500 group-hover:bg-white/10 group-hover:border-white/20 ${color}`}
        >
          <Icon size={32} />
        </motion.div>
        
        <motion.span 
          initial={{ opacity: 0, y: 10 }}
          whileHover={{ opacity: 1, y: 5 }}
          className="absolute -bottom-10 px-3 py-1 rounded-full bg-white/10 border border-white/10 text-[10px] uppercase tracking-widest font-bold backdrop-blur-md pointer-events-none whitespace-nowrap"
        >
          {name}
        </motion.span>
      </motion.div>
    </motion.div>
  );
}

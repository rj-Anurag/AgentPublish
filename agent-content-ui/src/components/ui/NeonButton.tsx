
import { motion } from 'framer-motion';
import type { HTMLMotionProps } from 'framer-motion';
import { cn } from '../../lib/utils';

interface NeonButtonProps extends HTMLMotionProps<"button"> {
  children: React.ReactNode;
  variant?: 'blue' | 'purple' | 'green' | 'red' | 'gray' | 'gold' | 'agave' | 'clay';
  className?: string;
  isLoading?: boolean;
}

const variantStyles = {
  blue: 'bg-neon-blue/20 text-neon-blue border-neon-blue/50 hover:bg-neon-blue/30 hover:shadow-[0_0_15px_rgba(59,130,246,0.5)]',
  purple: 'bg-neon-purple/20 text-neon-purple border-neon-purple/50 hover:bg-neon-purple/30 hover:shadow-[0_0_15px_rgba(139,92,246,0.5)]',
  green: 'bg-neon-green/20 text-neon-green border-neon-green/50 hover:bg-neon-green/30 hover:shadow-[0_0_15px_rgba(16,185,129,0.5)]',
  red: 'bg-neon-red/20 text-neon-red border-neon-red/50 hover:bg-neon-red/30 hover:shadow-[0_0_15px_rgba(239,68,68,0.5)]',
  gray: 'bg-white/5 text-gray-400 border-white/10 hover:bg-white/10 hover:text-white',
  gold: 'gold-shimmer overflow-hidden bg-gold-300 text-black border-gold-200/70 hover:shadow-[0_0_24px_rgba(180,157,92,0.45)]',
  agave: 'bg-agave-300/15 text-agave-100 border-agave-300/35 hover:bg-agave-300/25 hover:shadow-[0_0_18px_rgba(141,167,121,0.32)]',
  clay: 'bg-clay-200/15 text-clay-100 border-clay-200/35 hover:bg-clay-200/25 hover:shadow-[0_0_18px_rgba(183,102,82,0.32)]',
};

export function NeonButton({ children, variant = 'blue', className, isLoading, ...props }: NeonButtonProps) {
  return (
    <motion.button
      whileHover={{ scale: 1.05 }}
      whileTap={{ scale: 0.95 }}
      className={cn(
        "relative flex items-center justify-center gap-2 px-6 py-2 rounded-xl font-bold border transition-all duration-300",
        variantStyles[variant],
        isLoading && "opacity-70 cursor-not-allowed",
        className
      )}
      disabled={isLoading}
      {...props}
    >
      {isLoading ? (
        <svg className="animate-spin -ml-1 mr-2 h-4 w-4 text-current" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
          <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
        </svg>
      ) : null}
      {children}
    </motion.button>
  );
}

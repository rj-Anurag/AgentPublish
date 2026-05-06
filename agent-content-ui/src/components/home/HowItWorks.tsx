
import { motion } from 'framer-motion';
import { PenTool, CheckSquare, Rocket } from 'lucide-react';

export function HowItWorks() {
  const steps = [
    {
      icon: PenTool,
      title: 'Write Content',
      desc: 'Craft your masterpiece in our distraction-free markdown editor.',
      color: 'text-blue-400'
    },
    {
      icon: CheckSquare,
      title: 'Select Platforms',
      desc: 'Choose which platforms to target with platform-specific previews.',
      color: 'text-purple-400'
    },
    {
      icon: Rocket,
      title: 'Publish Everywhere',
      desc: 'One click triggers an automated sequence to all selected destinations.',
      color: 'text-green-400'
    }
  ];

  return (
    <section className="py-32 relative bg-black overflow-hidden">
      <div className="container mx-auto px-6">
        <div className="text-center mb-24">
          <h2 className="text-4xl md:text-6xl font-black mb-6 tracking-tight text-white">How It Works.</h2>
          <div className="h-1 w-20 bg-neon-blue mx-auto rounded-full" />
        </div>

        <div className="relative">
          {/* Animated Background Line */}
          <div className="absolute top-1/2 left-0 w-full h-[1px] bg-white/5 -translate-y-1/2 hidden lg:block">
            <motion.div
              animate={{ 
                x: ['-100%', '100%'],
                opacity: [0, 1, 0]
              }}
              transition={{
                duration: 3,
                repeat: Infinity,
                ease: "linear"
              }}
              className="w-40 h-full bg-gradient-to-r from-transparent via-neon-blue to-transparent"
            />
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-12 lg:gap-24 relative z-10">
            {steps.map((step, i) => (
              <motion.div
                key={i}
                initial={{ opacity: 0, y: 30 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true }}
                transition={{ delay: i * 0.2 }}
                className="flex flex-col items-center text-center group"
              >
                <div className={`w-24 h-24 rounded-3xl bg-white/5 border border-white/10 flex items-center justify-center mb-8 backdrop-blur-xl transition-all duration-500 group-hover:scale-110 group-hover:bg-white/10 group-hover:border-white/20 ${step.color}`}>
                  <step.icon size={40} />
                </div>
                <h3 className="text-2xl font-bold mb-4 text-white">{step.title}</h3>
                <p className="text-gray-500 leading-relaxed max-w-xs">
                  {step.desc}
                </p>
                
                {/* Step Number Badge */}
                <div className="mt-6 text-[10px] font-black tracking-[0.3em] text-gray-700 uppercase">
                  Step 0{i + 1}
                </div>
              </motion.div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}

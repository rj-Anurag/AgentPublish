/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        background: '#000000',
        glass: 'rgba(15, 15, 15, 0.7)',
        'glass-border': 'rgba(255, 255, 255, 0.05)',
        agave: {
          100: '#c7d4ba',
          200: '#a9bb95',
          300: '#8da779',
          400: '#5a7a5e',
        },
        clay: {
          100: '#d89a84',
          200: '#b76652',
          300: '#8a3d2f',
        },
        gold: {
          100: '#f3e4b1',
          200: '#d5bd73',
          300: '#b49d5c',
        },
        neon: {
          blue: '#3b82f6',
          purple: '#8b5cf6',
          green: '#10b981',
          red: '#ef4444',
          gray: '#333333'
        }
      },
      backgroundImage: {
        'gradient-radial': 'radial-gradient(var(--tw-gradient-stops))',
      },
      animation: {
        'blob': 'blob 7s infinite',
      },
      keyframes: {
        blob: {
          '0%': {
            transform: 'translate(0px, 0px) scale(1)',
          },
          '33%': {
            transform: 'translate(30px, -50px) scale(1.1)',
          },
          '66%': {
            transform: 'translate(-20px, 20px) scale(0.9)',
          },
          '100%': {
            transform: 'translate(0px, 0px) scale(1)',
          },
        }
      }
    },
  },
  plugins: [
    require('@tailwindcss/typography'),
  ],
}

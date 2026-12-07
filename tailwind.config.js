/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        obsidian: {
          bg: '#0F172A',
          surface: '#1E293B',
          elevated: '#334155',
          outline: '#475569',
        },
        professional: {
          blue: {
            DEFAULT: '#38BDF8',
            container: '#0C4A6E',
          },
          emerald: {
            DEFAULT: '#34D399',
            container: '#064E3B',
          },
          amber: {
            DEFAULT: '#FBBF24',
            container: '#78350F',
          },
          crimson: {
            DEFAULT: '#F87171',
            container: '#7F1D1D',
          },
          violet: {
            DEFAULT: '#A78BFA',
            container: '#4C1D95',
          }
        }
      },
      fontFamily: {
        sans: ['Plus Jakarta Sans', 'system-ui', 'sans-serif'],
        display: ['Space Grotesk', 'system-ui', 'sans-serif'],
        mono: ['JetBrains Mono', 'monospace'],
      }
    },
  },
  plugins: [],
}

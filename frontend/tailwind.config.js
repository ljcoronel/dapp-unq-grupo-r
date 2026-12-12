export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        stadium: {
          50: '#f7faf9',
          100: '#edf4f1',
          200: '#d6e4de',
          300: '#b2cabf',
          400: '#7fa494',
          500: '#587e6f',
          600: '#3f6457',
          700: '#314f46',
          800: '#293f38',
          900: '#22342f',
          950: '#111d19',
        },
        market: {
          emerald: '#047857',
          amber: '#b45309',
          coral: '#e11d48',
        },
      },
      ringColor: {
        focus: '#10b981',
      },
    },
  },
  plugins: [],
}

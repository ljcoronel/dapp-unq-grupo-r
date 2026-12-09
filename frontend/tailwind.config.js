export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        stadium: {
          50: '#0b1511',
          100: '#13221b',
          200: '#263a31',
          300: '#3b5549',
          400: '#617b6d',
          500: '#91a599',
          600: '#b2c2b9',
          700: '#cad6cf',
          800: '#e3ebe6',
          900: '#f1f5f2',
          950: '#f8faf9',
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

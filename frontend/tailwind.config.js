/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        shopzy: {
          lilac: '#A78BFA',
          purple: '#7552B8',
          white: '#FFFFFF',
          bg: '#F8F7FC',
          lavender: '#EDE7FA',
          ink: '#252238',
          muted: '#777487',
          border: '#E9E5F0',
        },
      },
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', 'Inter', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        card: '0 4px 20px -4px rgba(37, 34, 56, 0.06)',
        'card-hover': '0 10px 28px -6px rgba(117, 82, 184, 0.14)',
      },
    },
  },
  plugins: [],
};

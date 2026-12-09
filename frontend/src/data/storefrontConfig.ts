export const ANNOUNCEMENTS = [
  {
    id: 'free-shipping',
    text: 'Free delivery across India on orders above ₹499',
    linkLabel: 'Shop Today’s Deals',
    to: '/deals',
  },
  {
    id: 'lilac-fest',
    text: 'Season Launch Offers: Up to 45% off Electronics & Home Essentials',
    linkLabel: 'Explore Offers',
    to: '/catalog?sort=discount',
  },
  {
    id: 'support',
    text: '24/7 SHOPZY Customer Care & Hassle-Free 10-Day Returns',
    linkLabel: 'Customer Service',
    to: '/customer-service',
  },
];

export const DELIVERY_LOCATIONS = [
  { city: 'Bengaluru', pincode: '560001' },
  { city: 'Mumbai', pincode: '400001' },
  { city: 'New Delhi', pincode: '110001' },
  { city: 'Chennai', pincode: '600001' },
  { city: 'Hyderabad', pincode: '500001' },
  { city: 'Pune', pincode: '411001' },
];

export const POPULAR_SEARCHES = [
  'Sony WH-1000XM5',
  'MacBook Air',
  'Running Shoes',
  'Mixer Grinder',
  'Clean Code',
  'Niacinamide Serum',
  'Smartwatch',
  'Yoga Mat',
];

export const STORE_TESTIMONIALS = [
  {
    id: 'rev-1',
    customerName: 'Ananya Sharma',
    city: 'Bengaluru',
    rating: 5,
    title: 'Clean layout and effortless product discovery',
    comment:
      'Finding electronics and skincare essentials side by side feels effortless. Love the calm lilac interface without visual clutter.',
    purchasedItem: 'Sony WH-1000XM5 Wireless Headphones',
  },
  {
    id: 'rev-2',
    customerName: 'Rohan Kulkarni',
    city: 'Pune',
    rating: 5,
    title: 'Genuine products with clear INR pricing',
    comment:
      'Transparent MRP discounts, neat specification tables, and reliable delivery estimates for my pincode.',
    purchasedItem: 'Logitech MX Master 3S Mouse',
  },
  {
    id: 'rev-3',
    customerName: 'Meera Nair',
    city: 'Chennai',
    rating: 5,
    title: 'Great home & kitchen collection',
    comment:
      'Ordered the Prestige Iris mixer grinder and Philips smart lamp — clear specs and great value.',
    purchasedItem: 'Prestige Iris Plus 750W Mixer Grinder',
  },
];

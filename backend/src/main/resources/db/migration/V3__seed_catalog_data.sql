-- ==============================================================================
-- SHOPZY Flyway V3: Seed Realistic Indian E-Commerce Catalogue
-- 8 Main Categories, 38 Subcategories, 24 Brands, 104 Realistic Products
-- ==============================================================================

-- 1. MAIN CATEGORIES (8)
INSERT INTO categories (parent_id, name, slug, description, image_url, icon_name, display_order, active) VALUES
(NULL, 'Electronics', 'electronics', 'Smartphones, laptops, audio gear, cameras, wearables, and peripherals.', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=600&auto=format&fit=crop&q=80', 'laptop', 1, TRUE),
(NULL, 'Fashion', 'fashion', 'Contemporary men''s, women''s, and kids'' apparel, shoes, watches, and bags.', 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=600&auto=format&fit=crop&q=80', 'shirt', 2, TRUE),
(NULL, 'Home & Kitchen', 'home-kitchen', 'Kitchen appliances, cookware, furniture, lighting, storage, and bedding.', 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=600&auto=format&fit=crop&q=80', 'sofa', 3, TRUE),
(NULL, 'Beauty & Personal Care', 'beauty', 'Science-backed skincare, haircare, makeup, and grooming essentials.', 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=600&auto=format&fit=crop&q=80', 'sparkles', 4, TRUE),
(NULL, 'Books & Stationery', 'books', 'Programming classics, fiction, non-fiction, academic guides, and notebooks.', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=600&auto=format&fit=crop&q=80', 'book', 5, TRUE),
(NULL, 'Sports & Fitness', 'sports', 'Home gym weights, yoga mats, sportswear, and outdoor fitness gear.', 'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600&auto=format&fit=crop&q=80', 'dumbbell', 6, TRUE),
(NULL, 'Toys & Games', 'toys-games', 'Educational STEM kits, board games, and kids'' activity sets.', 'https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=600&auto=format&fit=crop&q=80', 'gamepad', 7, TRUE),
(NULL, 'Grocery & Daily Essentials', 'grocery', 'Specialty coffee, pantry staples, snacks, and household essentials.', 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=600&auto=format&fit=crop&q=80', 'shoppingBasket', 8, TRUE);

-- 2. SUBCATEGORIES (38) — Uses INSERT...SELECT...UNION ALL so MySQL 8 avoids Error 1093 self-referencing VALUES subqueries
INSERT INTO categories (parent_id, name, slug, description, display_order, active)
SELECT id, 'Smartphones', 'smartphones', '5G smartphones and flagship mobile devices', 1, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Laptops', 'laptops', 'Ultrabooks, developer laptops, and workstations', 2, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Tablets', 'tablets', 'Digital tablets for reading, sketching, and work', 3, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Headphones', 'headphones', 'ANC over-ear headphones and wireless earbuds', 4, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Speakers', 'speakers', 'Portable Bluetooth and smart speakers', 5, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Cameras', 'cameras', 'Mirrorless cameras and action gear', 6, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Smartwatches', 'smartwatches', 'AMOLED fitness and calling smartwatches', 7, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Computer Accessories', 'computer-accessories', 'Mice, mechanical keyboards, hubs, and monitors', 8, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Gaming Accessories', 'gaming-accessories', 'Controllers, gaming mice, and headsets', 9, TRUE FROM categories WHERE slug = 'electronics'
UNION ALL
SELECT id, 'Men''s Clothing', 'mens-clothing', 'Shirts, kurtas, polos, and chinos for men', 1, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Women''s Clothing', 'womens-clothing', 'Kurtis, dresses, tops, and ethnic wear', 2, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Kids'' Clothing', 'kids-clothing', 'Comfortable cotton wear for kids', 3, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Shoes', 'shoes', 'Running shoes, sneakers, and casual footwear', 4, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Watches', 'watches', 'Analog and chronograph wristwatches', 5, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Bags', 'bags', 'Laptop backpacks, duffels, and totes', 6, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Accessories', 'fashion-accessories', 'Belts, sunglasses, and wallets', 7, TRUE FROM categories WHERE slug = 'fashion'
UNION ALL
SELECT id, 'Furniture', 'furniture', 'Ergonomic desks, chairs, and compact tables', 1, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Kitchen Appliances', 'kitchen-appliances', 'Mixer grinders, air fryers, and kettles', 2, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Cookware', 'cookware', 'Tri-ply pans, pressure cookers, and flasks', 3, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Home Decor', 'home-decor', 'Planters, wall frames, and ceramic accents', 4, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Lighting', 'lighting', 'Desk lamps, floor lamps, and warm LEDs', 5, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Storage', 'storage', 'Modular pantry containers and organizers', 6, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Bedding', 'bedding', '300TC cotton bedsheets and orthopedic pillows', 7, TRUE FROM categories WHERE slug = 'home-kitchen'
UNION ALL
SELECT id, 'Skincare', 'skincare', 'Serums, sunscreens, cleansers, and moisturizers', 1, TRUE FROM categories WHERE slug = 'beauty'
UNION ALL
SELECT id, 'Haircare', 'haircare', 'Nourishing shampoos, conditioners, and serums', 2, TRUE FROM categories WHERE slug = 'beauty'
UNION ALL
SELECT id, 'Makeup', 'makeup', 'Lip tints, compact powders, and kajal', 3, TRUE FROM categories WHERE slug = 'beauty'
UNION ALL
SELECT id, 'Grooming', 'grooming', 'Beard trimmers, shavers, and grooming kits', 4, TRUE FROM categories WHERE slug = 'beauty'
UNION ALL
SELECT id, 'Programming Books', 'programming-books', 'Software engineering, algorithms, and system design', 1, TRUE FROM categories WHERE slug = 'books'
UNION ALL
SELECT id, 'Fiction', 'fiction', 'Bestselling contemporary and classic novels', 2, TRUE FROM categories WHERE slug = 'books'
UNION ALL
SELECT id, 'Non-Fiction', 'non-fiction', 'Productivity, history, and personal finance', 3, TRUE FROM categories WHERE slug = 'books'
UNION ALL
SELECT id, 'Notebooks', 'notebooks', 'Hardcover dot-grid and ruled notebooks', 4, TRUE FROM categories WHERE slug = 'books'
UNION ALL
SELECT id, 'Office Supplies', 'office-supplies', 'Fountain pens, desk pads, and organizers', 5, TRUE FROM categories WHERE slug = 'books'
UNION ALL
SELECT id, 'Gym Equipment', 'gym-equipment', 'Dumbbells, resistance bands, and kettlebells', 1, TRUE FROM categories WHERE slug = 'sports'
UNION ALL
SELECT id, 'Fitness Accessories', 'fitness-accessories', 'Bottles, skipping ropes, and foam rollers', 2, TRUE FROM categories WHERE slug = 'sports'
UNION ALL
SELECT id, 'Yoga Accessories', 'yoga-accessories', 'TPE yoga mats, blocks, and straps', 3, TRUE FROM categories WHERE slug = 'sports'
UNION ALL
SELECT id, 'Educational Toys', 'educational-toys', 'STEM building kits and magnetic tiles', 1, TRUE FROM categories WHERE slug = 'toys-games'
UNION ALL
SELECT id, 'Board Games', 'board-games', 'Strategy, chess, and family card games', 2, TRUE FROM categories WHERE slug = 'toys-games'
UNION ALL
SELECT id, 'Beverages', 'beverages', 'Single-estate coffee, green tea, and matcha', 1, TRUE FROM categories WHERE slug = 'grocery'
UNION ALL
SELECT id, 'Packaged Foods', 'packaged-foods', 'Dry fruits, oats, honey, and snacks', 2, TRUE FROM categories WHERE slug = 'grocery'
UNION ALL
SELECT id, 'Household Essentials', 'household-essentials', 'Eco cleaners and laundry pods', 3, TRUE FROM categories WHERE slug = 'grocery';

-- 3. BRANDS (24)
INSERT INTO brands (name, slug, tagline, active) VALUES
('Sony', 'sony', 'Studio Audio & Imaging', TRUE),
('Apple', 'apple', 'Silicon & Precision Hardware', TRUE),
('Samsung', 'samsung', 'Next-Gen Mobile & Displays', TRUE),
('OnePlus', 'oneplus', 'Fast & Smooth Mobile Tech', TRUE),
('boAt', 'boat', 'Lifestyle Audio & Wearables', TRUE),
('Logitech', 'logitech', 'Ergonomic Peripherals', TRUE),
('Dell', 'dell', 'Reliable Computing & Monitors', TRUE),
('Canon', 'canon', 'Mirrorless & Print Imaging', TRUE),
('Nike', 'nike', 'Performance Footwear & Apparel', TRUE),
('Puma', 'puma', 'Sportstyle Footwear & Gear', TRUE),
('Fabindia', 'fabindia', 'Handcrafted Natural Apparel', TRUE),
('Allen Solly', 'allen-solly', 'Smart Casual Wardrobe', TRUE),
('Titan', 'titan', 'Precision Indian Timepieces', TRUE),
('American Tourister', 'american-tourister', 'Durable Travel & Backpacks', TRUE),
('Prestige', 'prestige', 'Trusted Indian Kitchens', TRUE),
('Philips', 'philips', 'Everyday Home & Grooming Tech', TRUE),
('Milton', 'milton', 'Insulated Steel & Storage', TRUE),
('Wakefit', 'wakefit', 'Ergonomic Sleep & Home', TRUE),
('Minimalist', 'minimalist', 'Transparent Science Skincare', TRUE),
('Loreal Paris', 'loreal-paris', 'Haircare & Beauty Science', TRUE),
('OReilly', 'oreilly', 'Technical Engineering Literature', TRUE),
('Boldfit', 'boldfit', 'Everyday Home Fitness', TRUE),
('Funskool', 'funskool', 'Creative Play & Board Games', TRUE),
('Blue Tokai', 'blue-tokai', 'Indian Specialty Roasters', TRUE);

-- 4. PRODUCTS PART 1 (52 Products: Electronics & Fashion)
INSERT INTO products (sku, name, slug, brand_id, category_id, short_description, description, specifications_json, price, original_price, discount_percent, stock_quantity, rating_average, review_count, sold_count, featured, deal_of_day, trending, new_arrival, badge_label, warranty_info, return_policy, primary_image_url, active) VALUES
('ELEC-PHN-001', 'Apple iPhone 15 (128GB, Black)', 'apple-iphone-15-128gb-black',
 (SELECT id FROM brands WHERE slug='apple'), (SELECT id FROM categories WHERE slug='smartphones'),
 '6.1-inch Super Retina XDR display with A16 Bionic chip and 48MP main camera.',
 'Apple iPhone 15 brings Dynamic Island, a 48MP main camera with 2x telephoto option, USB-C connectivity, and Ceramic Shield durability.',
 '{"Display":"6.1-inch Super Retina XDR","Chip":"A16 Bionic","Storage":"128GB","Camera":"48MP + 12MP"}',
 69900.00, 79900.00, 13, 24, 4.85, 1420, 680, TRUE, TRUE, TRUE, FALSE, 'Best Seller', '1 Year Apple India Warranty', '7-day service center replacement',
 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-PHN-002', 'Samsung Galaxy S24 5G (256GB, Onyx Black)', 'samsung-galaxy-s24-5g-256gb',
 (SELECT id FROM brands WHERE slug='samsung'), (SELECT id FROM categories WHERE slug='smartphones'),
 'Compact 5G flagship with 120Hz Dynamic AMOLED 2X display and 50MP triple camera.',
 'Samsung Galaxy S24 delivers Armor Aluminum durability, 50MP pro-grade camera, 25W fast charging, and 7 years of OS upgrades.',
 '{"Display":"6.2-inch FHD+ AMOLED 120Hz","RAM":"8GB","Storage":"256GB","Battery":"4000 mAh"}',
 67999.00, 79999.00, 15, 19, 4.65, 641, 410, TRUE, TRUE, TRUE, FALSE, 'Deal of the Day', '1 Year Samsung India Warranty', '7-day replacement for defects',
 'https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-PHN-003', 'OnePlus 12R 5G (8GB RAM, 256GB, Cool Blue)', 'oneplus-12r-5g-256gb',
 (SELECT id FROM brands WHERE slug='oneplus'), (SELECT id FROM categories WHERE slug='smartphones'),
 'Snapdragon 8 Gen 2 powerhouse with 5500 mAh battery and 100W SUPERVOOC charging.',
 'OnePlus 12R pairs a 1.5K LTPO ProXDR display with 100W ultra-fast charging and Cryo-Velocity cooling.',
 '{"Processor":"Snapdragon 8 Gen 2","Battery":"5500 mAh","Charging":"100W SUPERVOOC","Storage":"256GB"}',
 41999.00, 45999.00, 9, 32, 4.60, 890, 520, FALSE, FALSE, TRUE, FALSE, 'Trending', '1 Year OnePlus Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-PHN-004', 'Samsung Galaxy M35 5G (6GB RAM, 128GB)', 'samsung-galaxy-m35-5g-128gb',
 (SELECT id FROM brands WHERE slug='samsung'), (SELECT id FROM categories WHERE slug='smartphones'),
 'Massive 6000 mAh battery with sAMOLED 120Hz display and Gorilla Glass Victus+.',
 'Built for two-day endurance, Samsung Galaxy M35 features Exynos 1380 5G, OIS 50MP camera, and stereo speakers.',
 '{"Battery":"6000 mAh","Display":"6.6-inch sAMOLED 120Hz","Camera":"50MP OIS"}',
 18499.00, 24499.00, 24, 48, 4.35, 1120, 740, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '1 Year Manufacturer Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1585060544812-6b45742d762f?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-LPT-001', 'Apple MacBook Air 13-inch M3 (8GB, 256GB SSD)', 'apple-macbook-air-13-m3-256gb',
 (SELECT id FROM brands WHERE slug='apple'), (SELECT id FROM categories WHERE slug='laptops'),
 'Fanless M3 ultrabook with 13.6-inch Liquid Retina display and 18-hour battery.',
 'Apple MacBook Air M3 weighs just 1.24 kg and powers through coding, photo editing, and multitasking silently all day.',
 '{"Processor":"Apple M3 8-Core","Memory":"8GB Unified","Storage":"256GB SSD","Display":"13.6-inch Liquid Retina"}',
 99900.00, 114900.00, 13, 14, 4.90, 924, 490, TRUE, FALSE, TRUE, FALSE, 'Best Seller', '1 Year Apple India Limited Warranty', '7-day service center replacement',
 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-LPT-002', 'Dell Inspiron 14 Plus Intel Core Ultra 5 (16GB, 512GB)', 'dell-inspiron-14-plus-core-ultra-5',
 (SELECT id FROM brands WHERE slug='dell'), (SELECT id FROM categories WHERE slug='laptops'),
 '14-inch 2.2K anti-glare developer laptop with 16GB LPDDR5x RAM and Thunderbolt 4.',
 'Dell Inspiron 14 Plus is engineered for software developers and analysts with crisp 16:10 display and backlit keyboard.',
 '{"Processor":"Intel Core Ultra 5 125H","RAM":"16GB LPDDR5x","Storage":"512GB NVMe SSD","Weight":"1.60 kg"}',
 74990.00, 89990.00, 17, 9, 4.50, 310, 195, TRUE, TRUE, FALSE, TRUE, 'New Arrival', '1 Year Dell Onsite Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-LPT-003', 'Dell XPS 13 OLED Intel Core Ultra 7 (16GB, 1TB)', 'dell-xps-13-oled-1tb',
 (SELECT id FROM brands WHERE slug='dell'), (SELECT id FROM categories WHERE slug='laptops'),
 'Machined aluminum 13.4-inch 3K OLED touchscreen ultrabook.',
 'Flagship compact workstation featuring CNC aluminum chassis, InfinityEdge OLED panel, and 1TB PCIe Gen 4 SSD.',
 '{"Processor":"Intel Core Ultra 7","RAM":"16GB","Storage":"1TB SSD","Display":"13.4-inch 3K OLED"}',
 129900.00, 149900.00, 13, 5, 4.80, 145, 72, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '1 Year Dell Premium Support', '7-day replacement',
 'https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-TAB-001', 'Apple iPad Air 11-inch M2 (128GB, Wi-Fi)', 'apple-ipad-air-11-m2-128gb',
 (SELECT id FROM brands WHERE slug='apple'), (SELECT id FROM categories WHERE slug='tablets'),
 'M2-powered Liquid Retina tablet supporting Apple Pencil Pro.',
 'Lightweight creative tablet with landscape stereo speakers, Wi-Fi 6E, and 12MP Center Stage front camera.',
 '{"Chip":"Apple M2","Display":"11-inch Liquid Retina","Storage":"128GB","Connectivity":"Wi-Fi 6E"}',
 56900.00, 59900.00, 5, 17, 4.85, 412, 260, FALSE, FALSE, TRUE, TRUE, 'New Arrival', '1 Year Apple Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-TAB-002', 'Samsung Galaxy Tab S9 FE (6GB, 128GB, S Pen Included)', 'samsung-galaxy-tab-s9-fe-128gb',
 (SELECT id FROM brands WHERE slug='samsung'), (SELECT id FROM categories WHERE slug='tablets'),
 'IP68 water-resistant 10.9-inch 90Hz tablet with inbox S Pen.',
 'Ideal for university notes and streaming, with 8000 mAh battery, AKG dual speakers, and expandable microSD slot.',
 '{"Display":"10.9-inch 90Hz LCD","RAM":"6GB","Storage":"128GB","Stylus":"S Pen Included"}',
 32999.00, 44999.00, 27, 21, 4.55, 520, 340, TRUE, TRUE, FALSE, FALSE, 'Deal of the Day', '1 Year Samsung Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1561154464-82e9adf32764?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-AUD-001', 'Sony WH-1000XM5 Wireless Noise Cancelling Headphones', 'sony-wh-1000xm5-wireless-anc-headphones',
 (SELECT id FROM brands WHERE slug='sony'), (SELECT id FROM categories WHERE slug='headphones'),
 'Dual-processor ANC over-ear headphones with 30-hour battery and multipoint pairing.',
 'Sony WH-1000XM5 delivers best-in-class noise cancellation with 8 microphones, soft fit leather, and crystal-clear call pickup.',
 '{"Driver":"30mm Carbon Fiber","Battery":"30 Hours","Connectivity":"Bluetooth 5.2 / 3.5mm","Weight":"250 g"}',
 26990.00, 34990.00, 23, 18, 4.80, 1842, 960, TRUE, TRUE, TRUE, FALSE, 'Deal of the Day', '1 Year Sony India Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-AUD-002', 'Sony WF-1000XM5 True Wireless ANC Earbuds', 'sony-wf-1000xm5-tws-earbuds',
 (SELECT id FROM brands WHERE slug='sony'), (SELECT id FROM categories WHERE slug='headphones'),
 'Compact flagship TWS earbuds with LDAC Hi-Res Audio and bone-conduction voice sensor.',
 'Engineered for commuters and audiophiles with Dynamic Driver X and up to 24 hours total playback with case.',
 '{"Battery":"8h + 16h Case","Codec":"LDAC / AAC / SBC","WaterResistance":"IPX4"}',
 21990.00, 29990.00, 27, 15, 4.70, 620, 380, FALSE, TRUE, TRUE, FALSE, 'Deal of the Day', '1 Year Sony Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-AUD-003', 'boAt Nirvana Ion ANC Wireless Earbuds (120H Playback)', 'boat-nirvana-ion-anc-earbuds',
 (SELECT id FROM brands WHERE slug='boat'), (SELECT id FROM categories WHERE slug='headphones'),
 '32dB Active Noise Cancellation with dual EQ modes and 120-hour total playback.',
 'Budget-friendly Indian favorite with quad mics ENx call clarity, in-ear detection, and BEAST low-latency mode.',
 '{"ANC":"32dB Hybrid","Playback":"120 Hours Total","Charging":"USB-C ASAP Charge"}',
 1999.00, 7990.00, 75, 95, 4.30, 3420, 2100, TRUE, TRUE, TRUE, FALSE, 'Best Seller', '1 Year boAt Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-AUD-004', 'OnePlus Bullets Wireless Z2 ANC Neckband', 'oneplus-bullets-wireless-z2-anc',
 (SELECT id FROM brands WHERE slug='oneplus'), (SELECT id FROM categories WHERE slug='headphones'),
 '45dB Hybrid ANC magnetic neckband with 12.4mm dynamic bass drivers.',
 '10 minutes of charging delivers 20 hours of audio playback with IP55 sweat resistance.',
 '{"ANC":"45dB Hybrid","Driver":"12.4mm Dynamic","Battery":"28 Hours"}',
 1999.00, 2499.00, 20, 62, 4.45, 2890, 1750, FALSE, FALSE, FALSE, FALSE, 'Best Seller', '1 Year OnePlus Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1583394838336-acd977736f90?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-SPK-001', 'boAt Stone 1200F 14W Portable Bluetooth Speaker', 'boat-stone-1200f-bluetooth-speaker',
 (SELECT id FROM brands WHERE slug='boat'), (SELECT id FROM categories WHERE slug='speakers'),
 '14W RMS stereo sound with RGB LEDs, IPX7 waterproof body, and TWS pairing.',
 'Rugged portable party speaker with 9-hour battery, USB-C port, and built-in FM/AUX support.',
 '{"Output":"14W RMS","WaterResistance":"IPX7","Battery":"Up to 9 Hours"}',
 3299.00, 6990.00, 53, 41, 4.40, 1640, 910, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '1 Year boAt Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-SPK-002', 'Sony SRS-XB100 Compact Extra Bass Bluetooth Speaker', 'sony-srs-xb100-bluetooth-speaker',
 (SELECT id FROM brands WHERE slug='sony'), (SELECT id FROM categories WHERE slug='speakers'),
 'Pocket-sized IP67 waterproof speaker with Sound Diffusion Processor.',
 '16-hour battery life, versatile multiway strap, and echo-cancelling speakerphone.',
 '{"Battery":"16 Hours","Protection":"IP67 Waterproof & Dustproof","Charging":"USB-C"}',
 3990.00, 5990.00, 33, 28, 4.60, 740, 420, FALSE, FALSE, TRUE, FALSE, NULL, '1 Year Sony Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1589003077984-894e133dabab?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-CAM-001', 'Canon EOS R50 24.2MP Mirrorless Camera (18-45mm Kit)', 'canon-eos-r50-mirrorless-18-45mm',
 (SELECT id FROM brands WHERE slug='canon'), (SELECT id FROM categories WHERE slug='cameras'),
 'Lightweight APS-C 4K vlogging mirrorless camera with Dual Pixel CMOS AF II.',
 'Captures 24.2MP stills and oversampled 4K 30p video with vari-angle touchscreen.',
 '{"Sensor":"24.2MP APS-C CMOS","Video":"4K 30p Oversampled","Mount":"Canon RF-S"}',
 65990.00, 75995.00, 13, 7, 4.80, 215, 95, TRUE, FALSE, FALSE, TRUE, 'New Arrival', '2 Years Canon India Warranty', '7-day service check replacement',
 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-CAM-002', 'Sony ZV-E10L APS-C Vlogging Mirrorless Camera', 'sony-zv-e10l-vlogging-camera',
 (SELECT id FROM brands WHERE slug='sony'), (SELECT id FROM categories WHERE slug='cameras'),
 'Creator-focused interchangeable lens camera with directional 3-capsule mic.',
 'Features Product Showcase setting, real-time Eye AF, and 16-50mm power zoom lens.',
 '{"Sensor":"24.2MP Exmor CMOS","Audio":"3-Capsule Mic + Windscreen","Lens":"16-50mm OSS"}',
 58990.00, 69990.00, 16, 0, 4.75, 310, 180, FALSE, FALSE, FALSE, FALSE, NULL, '2 Years Sony Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-WCH-001', 'boAt Wave Sigma 3 Bluetooth Calling Smartwatch', 'boat-wave-sigma-3-smartwatch',
 (SELECT id FROM brands WHERE slug='boat'), (SELECT id FROM categories WHERE slug='smartwatches'),
 '2.01-inch HD display smartwatch with turn-by-turn navigation and 700+ sports modes.',
 'Track heart rate, SpO2, sleep stages, and take Bluetooth calls straight from your wrist.',
 '{"Display":"2.01-inch HD","Protection":"IP67","Battery":"Up to 7 Days"}',
 1599.00, 4999.00, 68, 72, 4.30, 2450, 1580, TRUE, TRUE, FALSE, TRUE, 'Deal of the Day', '1 Year boAt Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-WCH-002', 'Samsung Galaxy Watch 6 LTE (44mm, Graphite)', 'samsung-galaxy-watch-6-lte-44mm',
 (SELECT id FROM brands WHERE slug='samsung'), (SELECT id FROM categories WHERE slug='smartwatches'),
 'Sapphire crystal WearOS smartwatch with body composition and sleep coaching.',
 'Seamless Galaxy ecosystem integration with LTE calling, NFC payments, and 5ATM durability.',
 '{"CaseSize":"44mm","Crystal":"Sapphire Glass","Connectivity":"Bluetooth + LTE + NFC"}',
 25999.00, 36999.00, 30, 13, 4.65, 390, 210, FALSE, TRUE, TRUE, FALSE, 'Deal of the Day', '1 Year Samsung Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-ACC-001', 'Logitech MX Master 3S Performance Wireless Mouse', 'logitech-mx-master-3s-wireless-mouse',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='computer-accessories'),
 '8000 DPI quiet-click ergonomic mouse with MagSpeed electromagnetic scroll.',
 'Works seamlessly across 3 laptops with USB-C fast charging and glass-surface tracking.',
 '{"DPI":"8000 DPI Darkfield","Battery":"70 Days USB-C","Connectivity":"Bluetooth / Logi Bolt"}',
 8995.00, 11495.00, 22, 34, 4.85, 1120, 690, TRUE, FALSE, TRUE, FALSE, 'Best Seller', '1 Year Logitech Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-ACC-002', 'Logitech MX Keys S Wireless Illuminated Keyboard', 'logitech-mx-keys-s-keyboard',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='computer-accessories'),
 'Low-profile spherically dished keys with smart backlighting and multi-OS layout.',
 'Precision scissor-switch typing crafted for developers and writers with Smart Actions.',
 '{"Layout":"Full-Size Mac/Windows","Backlight":"Proximity Smart LED","Battery":"10 Days Backlit"}',
 9995.00, 12995.00, 23, 21, 4.75, 480, 270, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '1 Year Logitech Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-ACC-003', 'Dell UltraSharp 27-inch QHD USB-C Hub Monitor (U2724DE)', 'dell-ultrasharp-27-qhd-usbc-monitor',
 (SELECT id FROM brands WHERE slug='dell'), (SELECT id FROM categories WHERE slug='computer-accessories'),
 '120Hz IPS Black QHD panel with 90W USB-C power delivery and RJ45 Ethernet.',
 'Single-cable workstation monitor with TUV Eye Comfort 5-star ambient light sensor.',
 '{"Resolution":"2560x1440 QHD 120Hz","Panel":"IPS Black","PowerDelivery":"90W USB-C"}',
 39990.00, 52000.00, 23, 8, 4.80, 195, 110, FALSE, FALSE, TRUE, FALSE, NULL, '3 Years Dell ProSupport', '7-day replacement',
 'https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-GAM-001', 'Logitech G304 Lightspeed Wireless Gaming Mouse', 'logitech-g304-lightspeed-gaming-mouse',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='gaming-accessories'),
 'HERO 12K sensor 1ms wireless gaming mouse with 250-hour AA battery life.',
 'Lightweight 99g esports mouse featuring 6 programmable buttons and onboard memory.',
 '{"Sensor":"HERO 12,000 DPI","PollingRate":"1000Hz (1ms)","Weight":"99 g"}',
 2895.00, 3995.00, 28, 46, 4.70, 2150, 1320, FALSE, TRUE, TRUE, FALSE, 'Deal of the Day', '2 Years Logitech Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-GAM-002', 'Sony DualSense Wireless Controller (Cosmic Red)', 'sony-dualsense-controller-cosmic-red',
 (SELECT id FROM brands WHERE slug='sony'), (SELECT id FROM categories WHERE slug='gaming-accessories'),
 'Haptic feedback and adaptive trigger wireless controller for PS5 & PC.',
 'Feel responsive resistance and subtle textures via dual actuators and built-in mic.',
 '{"Compatibility":"PS5, Windows PC, Mac","Connectivity":"Bluetooth 5.1 / USB-C"}',
 5690.00, 6390.00, 11, 22, 4.85, 890, 540, FALSE, FALSE, FALSE, FALSE, 'Best Seller', '1 Year Sony Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?w=600&auto=format&fit=crop&q=80', TRUE),

-- FASHION
('FASH-MEN-001', 'Fabindia Pure Cotton Handloom Straight Kurta', 'fabindia-cotton-handloom-kurta',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='mens-clothing'),
 'Breathable 100% handloom cotton kurta tailored for all-day Indian comfort.',
 'Classic mandarin collar kurta woven in breathable cotton, suitable for office or festive gatherings.',
 '{"Fabric":"100% Pure Cotton","Fit":"Regular Straight","Sleeve":"Full Sleeve"}',
 1899.00, 2499.00, 24, 42, 4.60, 412, 290, TRUE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '15-day easy exchange/return',
 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-MEN-002', 'Allen Solly Slim Fit Oxford Cotton Casual Shirt', 'allen-solly-oxford-cotton-shirt',
 (SELECT id FROM brands WHERE slug='allen-solly'), (SELECT id FROM categories WHERE slug='mens-clothing'),
 'Crisp button-down collar Oxford cotton shirt in soft lavender hue.',
 'Tailored slim-fit shirt crafted from combed cotton with subtle texture for smart-casual days.',
 '{"Fabric":"100% Cotton Oxford","Fit":"Slim Fit","Collar":"Button-Down"}',
 1499.00, 2299.00, 35, 58, 4.45, 730, 490, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-MEN-003', 'Allen Solly Stretch Cotton Chino Trousers (Navy)', 'allen-solly-stretch-chino-navy',
 (SELECT id FROM brands WHERE slug='allen-solly'), (SELECT id FROM categories WHERE slug='mens-clothing'),
 'Tapered stretch cotton chinos with 4-pocket tailored finish.',
 '98% cotton 2% elastane chinos offering wrinkle resistance and breathable comfort.',
 '{"Fabric":"98% Cotton, 2% Elastane","Fit":"Tapered Slim"}',
 1799.00, 2599.00, 31, 35, 4.40, 510, 315, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-MEN-004', 'Nike Dri-FIT Everyday Training Crew T-Shirt', 'nike-drifit-training-crew-tshirt',
 (SELECT id FROM brands WHERE slug='nike'), (SELECT id FROM categories WHERE slug='mens-clothing'),
 'Moisture-wicking lightweight performance tee for gym and running.',
 'Nike Dri-FIT technology moves sweat away from skin for quicker evaporation.',
 '{"Technology":"Nike Dri-FIT","Material":"Polyester-Cotton Jersey"}',
 1395.00, 1795.00, 22, 64, 4.55, 620, 430, FALSE, FALSE, TRUE, FALSE, 'Trending', 'N/A', '14-day returnable',
 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WMN-001', 'Fabindia Floral Block-Print Cotton A-Line Kurti', 'fabindia-floral-cotton-aline-kurti',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='womens-clothing'),
 'Hand-block printed breathable cotton A-line kurti with three-quarter sleeves.',
 'Crafted by artisans using natural dyes on soft 60s cambric cotton.',
 '{"Fabric":"100% Cotton Cambric","Pattern":"Hand-Block Floral","Length":"Calf Length"}',
 2199.00, 2799.00, 21, 37, 4.70, 580, 410, TRUE, FALSE, TRUE, TRUE, 'New Arrival', 'N/A', '15-day easy return',
 'https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WMN-002', 'Allen Solly Woman Pleated Midi Work Dress', 'allen-solly-pleated-midi-dress',
 (SELECT id FROM brands WHERE slug='allen-solly'), (SELECT id FROM categories WHERE slug='womens-clothing'),
 'Structured pastel lilac A-line midi dress with waist tie.',
 'Breathable crepe blend dress suited for office presentations and evening dinners.',
 '{"Fabric":"Soft Crepe Blend","Silhouette":"A-Line Midi"}',
 2499.00, 3699.00, 32, 26, 4.50, 320, 190, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WMN-003', 'Puma Studio High-Waist Training Leggings', 'puma-studio-high-waist-leggings',
 (SELECT id FROM brands WHERE slug='puma'), (SELECT id FROM categories WHERE slug='womens-clothing'),
 'dryCELL 4-way stretch high-rise yoga and studio leggings.',
 'Squat-proof matte fabric with hidden waistband key pocket.',
 '{"Technology":"dryCELL","Rise":"High-Waist"}',
 1899.00, 2999.00, 37, 33, 4.55, 410, 275, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '14-day returnable',
 'https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-KID-001', 'Fabindia Kids Organic Cotton Kurta Pajama Set', 'fabindia-kids-organic-cotton-kurta-set',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='kids-clothing'),
 'Gentle organic cotton festive kurta and drawstring pajama set for kids.',
 'Pre-washed skin-friendly cotton with soft seams for active children aged 3–10.',
 '{"Fabric":"100% Organic Cotton","Set":"Kurta + Pajama"}',
 1299.00, 1699.00, 24, 29, 4.75, 190, 130, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-KID-002', 'Puma Junior Graphic Cotton Hoodie', 'puma-junior-graphic-cotton-hoodie',
 (SELECT id FROM brands WHERE slug='puma'), (SELECT id FROM categories WHERE slug='kids-clothing'),
 'Soft French terry pullover hoodie with kangaroo pocket for kids.',
 'Warm yet breathable cotton blend hoodie built for school and weekend play.',
 '{"Fabric":"80% Cotton, 20% Polyester","Care":"Machine Wash"}',
 1499.00, 2299.00, 35, 34, 4.50, 245, 160, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '14-day returnable',
 'https://images.unsplash.com/photo-1519457431-44ccd64a579b?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-SHO-001', 'Nike Revolution 7 Men''s Road Running Shoes', 'nike-revolution-7-mens-running-shoes',
 (SELECT id FROM brands WHERE slug='nike'), (SELECT id FROM categories WHERE slug='shoes'),
 'Plush foam midsole cushioning and breathable mesh upper for daily road runs.',
 'Nike Revolution 7 offers a soft, smooth ride with extra forefoot room and durable rubber traction.',
 '{"Upper":"Engineered Mesh","Midsole":"Soft EVA Foam","Closure":"Lace-Up"}',
 3295.00, 3695.00, 11, 29, 4.55, 780, 560, TRUE, FALSE, TRUE, FALSE, 'Trending', '6 Months Warranty', '14-day easy size exchange',
 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-SHO-002', 'Puma Smashic Unisex Classic Sneakers', 'puma-smashic-unisex-sneakers',
 (SELECT id FROM brands WHERE slug='puma'), (SELECT id FROM categories WHERE slug='shoes'),
 'Tennis-inspired white court sneakers with SoftFoam+ cushioned insole.',
 'Everyday street sneakers featuring clean stitching and non-marking rubber sole.',
 '{"Insole":"SoftFoam+","Upper":"Synthetic Leather","Sole":"Rubber"}',
 2399.00, 4499.00, 47, 51, 4.45, 1340, 890, TRUE, TRUE, TRUE, FALSE, 'Deal of the Day', '3 Months Warranty', '14-day size exchange',
 'https://images.unsplash.com/photo-1549298916-b41d501d3772?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-SHO-003', 'Nike Air Winflo 11 Women''s Running Shoes', 'nike-air-winflo-11-womens-shoes',
 (SELECT id FROM brands WHERE slug='nike'), (SELECT id FROM categories WHERE slug='shoes'),
 'Full-length Nike Air cushioning with Cushlon 3.0 foam for responsive runs.',
 'Engineered single-layer mesh keeps feet cool on long morning runs.',
 '{"Cushioning":"Full-Length Nike Air","Drop":"10mm"}',
 7495.00, 8695.00, 14, 16, 4.75, 290, 165, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '6 Months Warranty', '14-day returnable',
 'https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WCH-001', 'Titan Neo Splash Analog Quartz Watch (Blue Dial)', 'titan-neo-splash-analog-watch',
 (SELECT id FROM brands WHERE slug='titan'), (SELECT id FROM categories WHERE slug='watches'),
 '42mm brushed stainless steel case with 5ATM water resistance and date window.',
 'Classic Indian formal-casual timepiece with mineral glass and leather strap.',
 '{"DialSize":"42mm","Movement":"Quartz Analog","WaterResistance":"5ATM"}',
 5495.00, 6995.00, 21, 23, 4.65, 680, 410, FALSE, FALSE, FALSE, FALSE, 'Best Seller', '2 Years Titan India Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1524592094714-0f0654e20314?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WCH-002', 'Titan Raga Viva Rose Gold Women''s Dress Watch', 'titan-raga-viva-rose-gold-watch',
 (SELECT id FROM brands WHERE slug='titan'), (SELECT id FROM categories WHERE slug='watches'),
 'Sleek mother-of-pearl dial dress watch with metal bracelet clasp.',
 'Designed for festive and evening styling with scratch-resistant mineral crystal.',
 '{"DialColor":"Mother of Pearl","Strap":"Rose Gold Metal","WaterResistance":"3ATM"}',
 4895.00, 5995.00, 18, 19, 4.75, 420, 250, FALSE, FALSE, TRUE, FALSE, NULL, '2 Years Titan Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-BAG-001', 'American Tourister Valex 28L Laptop Backpack', 'american-tourister-valex-28l-backpack',
 (SELECT id FROM brands WHERE slug='american-tourister'), (SELECT id FROM categories WHERE slug='bags'),
 'Water-repellent 28L commuter backpack with padded 15.6-inch laptop sleeve.',
 'Features Tractum suspension straps, 3 spacious compartments, and side bottle pocket.',
 '{"Capacity":"28 Liters","LaptopSleeve":"Up to 15.6 inch","Material":"Polyester"}',
 1449.00, 2899.00, 50, 74, 4.45, 3150, 2240, TRUE, TRUE, TRUE, FALSE, 'Best Seller', '1 Year Global Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-BAG-002', 'American Tourister Kamiliant 68cm Hard-Sided Trolley', 'american-tourister-kamiliant-68cm-trolley',
 (SELECT id FROM brands WHERE slug='american-tourister'), (SELECT id FROM categories WHERE slug='bags'),
 'Lightweight polypropylene 4-spinner medium check-in suitcase with TSA lock.',
 'Scratch-resistant textured shell with 360-degree dual spinner wheels.',
 '{"Size":"68 cm (Medium)","Material":"Polypropylene","Lock":"3-Digit TSA Lock"}',
 3799.00, 7900.00, 52, 18, 4.50, 940, 580, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '3 Years Global Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-ACC-001', 'Titan Polarized Aviator UV400 Sunglasses', 'titan-polarized-aviator-sunglasses',
 (SELECT id FROM brands WHERE slug='titan'), (SELECT id FROM categories WHERE slug='fashion-accessories'),
 'Glare-blocking polarized lenses in lightweight gunmetal alloy frame.',
 '100% UVA/UVB protection ideal for highway driving and bright afternoons.',
 '{"Lens":"Polarized UV400","Frame":"Stainless Alloy"}',
 1599.00, 2499.00, 36, 40, 4.40, 280, 175, FALSE, FALSE, FALSE, FALSE, NULL, '6 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=600&auto=format&fit=crop&q=80', TRUE),

-- HOME & KITCHEN START
('HOME-FUR-001', 'Wakefit Aries Engineered Wood Study Desk (Walnut)', 'wakefit-aries-study-desk-walnut',
 (SELECT id FROM brands WHERE slug='wakefit'), (SELECT id FROM categories WHERE slug='furniture'),
 'Spacious 120cm home-office desk with dual storage shelves and cable grommet.',
 'Termite-resistant 18mm engineered wood desk built for dual-monitor setups.',
 '{"Dimensions":"120 x 60 x 75 cm","Material":"Engineered Wood","Assembly":"Free Installation"}',
 5499.00, 8999.00, 39, 12, 4.50, 720, 410, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '1 Year Wakefit Warranty', '10-day replacement for transit damage',
 'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-FUR-002', 'Wakefit Gravita Pro Ergonomic Mesh Office Chair', 'wakefit-gravita-ergonomic-mesh-chair',
 (SELECT id FROM brands WHERE slug='wakefit'), (SELECT id FROM categories WHERE slug='furniture'),
 'Adjustable lumbar support, 2D armrests, and breathable Korean mesh back.',
 'Class-4 hydraulic gas lift with synchro-tilt lock for 8+ hours of comfortable work.',
 '{"WeightCapacity":"120 kg","Backrest":"Breathable Mesh + Lumbar","Warranty":"3 Years"}',
 7999.00, 12999.00, 38, 15, 4.65, 1140, 650, TRUE, FALSE, TRUE, FALSE, 'Best Seller', '3 Years Wakefit Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-APP-001', 'Prestige Iris Plus 750W Mixer Grinder with 4 Jars', 'prestige-iris-plus-750w-mixer-grinder',
 (SELECT id FROM brands WHERE slug='prestige'), (SELECT id FROM categories WHERE slug='kitchen-appliances'),
 'Heavy-duty 750W copper motor with 3 stainless steel jars and 1 juicer jar.',
 'Handles tough turmeric, dosa batter, and smoothies with thermal overload protector.',
 '{"Power":"750 Watts","Jars":"3 SS Jars + 1 Juicer Jar","Speed":"3 Speed + Pulse"}',
 3199.00, 6295.00, 49, 25, 4.45, 3890, 2600, TRUE, TRUE, FALSE, FALSE, 'Deal of the Day', '2 Years Prestige Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1570222094114-d054a817e56b?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-APP-002', 'Philips HD9200/90 Digital Rapid Air Fryer (4.1L)', 'philips-hd9200-air-fryer-4l',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='kitchen-appliances'),
 'Starfish Rapid Air technology cooks crispy snacks with up to 90% less fat.',
 'Compact 4.1L basket with dishwasher-safe QuickClean parts and 60-minute timer.',
 '{"Capacity":"4.1 Liters","Power":"1400 Watts","Temperature":"80-200 C"}',
 6499.00, 9995.00, 35, 19, 4.70, 2450, 1490, TRUE, TRUE, TRUE, FALSE, 'Best Seller', '2 Years Philips Global Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-APP-003', 'Prestige PKOSS 1.5L Electric Kettle (Stainless Steel)', 'prestige-pkoss-15l-electric-kettle',
 (SELECT id FROM brands WHERE slug='prestige'), (SELECT id FROM categories WHERE slug='kitchen-appliances'),
 '1500W concealed heating element with auto shut-off and 360-degree swivel base.',
 'Boils 1.5L water in minutes for tea, coffee, and instant soups.',
 '{"Capacity":"1.5 Liters","Power":"1500 Watts","Body":"304 Stainless Steel"}',
 699.00, 1445.00, 52, 85, 4.35, 5120, 3900, FALSE, TRUE, FALSE, FALSE, 'Best Seller', '1 Year Prestige Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-CKW-001', 'Prestige Svachh Tri-Ply Stainless Steel Pressure Cooker (3L)', 'prestige-svachh-triply-cooker-3l',
 (SELECT id FROM brands WHERE slug='prestige'), (SELECT id FROM categories WHERE slug='cookware'),
 'Spill-control deep lid with induction-compatible 3-layer tri-ply steel body.',
 'Even heat distribution prevents burning and keeps kitchen counters clean.',
 '{"Capacity":"3 Liters","Base":"Gas & Induction Compatible","Material":"Tri-Ply 304 Steel"}',
 2499.00, 3850.00, 35, 31, 4.60, 1290, 820, FALSE, FALSE, FALSE, FALSE, NULL, '5 Years Prestige Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1584990347449-a2d4c2c044c9?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-CKW-002', 'Milton Thermosteel Flip Lid Insulated Flask (1000ml)', 'milton-thermosteel-flask-1000ml',
 (SELECT id FROM brands WHERE slug='milton'), (SELECT id FROM categories WHERE slug='cookware'),
 'Copper-coated double-wall vacuum steel flask keeping drinks hot/cold 24 hours.',
 'Rust-proof 18/8 stainless steel flask ideal for office, gym, and road travel.',
 '{"Capacity":"1000 ml","Insulation":"24H Hot / Cold","Material":"SS 304"}',
 899.00, 1185.00, 24, 110, 4.55, 6420, 4800, FALSE, FALSE, TRUE, FALSE, 'Best Seller', '1 Year Milton Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-DEC-001', 'Fabindia Hand-Glazed Terracotta Indoor Planter Set', 'fabindia-terracotta-indoor-planter-set',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='home-decor'),
 'Set of 2 matte lavender-and-ivory ceramic planters with drainage trays.',
 'Hand-finished stoneware pots crafted for indoor snake plants and pothos.',
 '{"SetCount":"2 Planters + Trays","Diameter":"14 cm & 11 cm","Material":"Glazed Ceramic"}',
 1199.00, 1599.00, 25, 22, 4.65, 185, 110, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '10-day replacement for breakage',
 'https://images.unsplash.com/photo-1485955900006-10f4d324d411?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-LGT-001', 'Philips Smart Wi-Fi 9W RGBW LED Desk & Bedside Lamp', 'philips-smart-wifi-led-table-lamp',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='lighting'),
 '16 million colors & tunable warm-to-cool white light via WiZ app and Alexa.',
 'Soft diffused cylindrical lamp with flicker-free eye comfort optics.',
 '{"Wattage":"9W","ColorTemp":"2700K-6500K + RGB","Control":"Wi-Fi App / Voice"}',
 1699.00, 2499.00, 32, 27, 4.60, 440, 285, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '2 Years Philips Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-STR-001', 'Milton Airtight Modular Kitchen Storage Containers (Set of 12)', 'milton-airtight-storage-containers-12',
 (SELECT id FROM brands WHERE slug='milton'), (SELECT id FROM categories WHERE slug='storage'),
 'BPA-free stackable pantry jars with silicone-ring airtight lids.',
 'Keeps pulses, dry fruits, pasta, and snacks crisp and moisture-free.',
 '{"Count":"12 Jars (250ml to 1600ml)","Material":"Food-Grade BPA-Free PET"}',
 1099.00, 1899.00, 42, 45, 4.45, 910, 620, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-BED-001', 'Wakefit 300TC 100% Cotton Queen Fitted Bedsheet Set', 'wakefit-300tc-cotton-queen-bedsheet',
 (SELECT id FROM brands WHERE slug='wakefit'), (SELECT id FROM categories WHERE slug='bedding'),
 'Sateen-weave 300 thread count combed cotton sheet with 2 pillow covers.',
 'Breathable year-round softness with deep 12-inch elastic pockets.',
 '{"Size":"Queen (90x100 inch)","ThreadCount":"300 TC Combed Cotton","Includes":"1 Sheet + 2 Pillow Covers"}',
 1399.00, 2199.00, 36, 38, 4.60, 1180, 790, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-BED-002', 'Wakefit Hollow Fiber Sleeping Pillows (Set of 2)', 'wakefit-sleeping-pillows-set-of-2',
 (SELECT id FROM brands WHERE slug='wakefit'), (SELECT id FROM categories WHERE slug='bedding'),
 'Soft-medium loft microfiber pillows with breathable cotton shell.',
 'Retains bounce and neck alignment for side and back sleepers.',
 '{"Dimensions":"68 x 43 cm","SetCount":"2 Pillows","Washable":"Machine Washable"}',
 749.00, 1199.00, 38, 60, 4.50, 3240, 2400, FALSE, FALSE, TRUE, FALSE, 'Best Seller', '6 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=600&auto=format&fit=crop&q=80', TRUE);

-- 4. PRODUCTS PART 2 (52 More Products -> 104 Total)
INSERT INTO products (sku, name, slug, brand_id, category_id, short_description, description, specifications_json, price, original_price, discount_percent, stock_quantity, rating_average, review_count, sold_count, featured, deal_of_day, trending, new_arrival, badge_label, warranty_info, return_policy, primary_image_url, active) VALUES
-- BEAUTY & PERSONAL CARE
('BTY-SKN-001', 'Minimalist 10% Niacinamide + Zinc Face Serum (30ml)', 'minimalist-niacinamide-10-face-serum-30ml',
 (SELECT id FROM brands WHERE slug='minimalist'), (SELECT id FROM categories WHERE slug='skincare'),
 'Fragrance-free clarifying serum that reduces blemishes and regulates sebum.',
 'Formulated with DSM Niacinamide and 1% Zinc PCA to strengthen the skin barrier and refine enlarged pores.',
 '{"Volume":"30 ml","Actives":"10% Niacinamide, 1% Zinc","Fragrance":"Fragrance-Free"}',
 569.00, 599.00, 5, 92, 4.75, 4210, 3100, TRUE, FALSE, TRUE, FALSE, 'Best Seller', 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-SKN-002', 'Minimalist SPF 50 PA++++ Multi-Vitamin Sunscreen (50g)', 'minimalist-spf-50-sunscreen-50g',
 (SELECT id FROM brands WHERE slug='minimalist'), (SELECT id FROM categories WHERE slug='skincare'),
 'Broad-spectrum lightweight sunscreen with zero white cast.',
 'Enriched with Vitamins A, B3, B5, E, and F for daily UVA/UVB protection in humid Indian weather.',
 '{"SPF":"SPF 50 PA++++","Weight":"50 g","Finish":"Matte No White Cast"}',
 379.00, 399.00, 5, 115, 4.65, 3680, 2750, FALSE, FALSE, TRUE, FALSE, 'Best Seller', 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-SKN-003', 'Minimalist 2% Salicylic Acid Gentle Face Cleanser (100ml)', 'minimalist-salicylic-acid-cleanser-100ml',
 (SELECT id FROM brands WHERE slug='minimalist'), (SELECT id FROM categories WHERE slug='skincare'),
 'Sulfate-free foaming BHA cleanser for acne-prone and oily skin.',
 'Deep-cleans pores with 2% Salicylic Acid and LHA without stripping natural moisture.',
 '{"Volume":"100 ml","Actives":"2% Salicylic Acid + LHA","pH":"4.5 - 5.5"}',
 284.00, 299.00, 5, 88, 4.55, 2940, 2100, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-SKN-004', 'Loreal Paris Glycolic Bright 1% Serum (30ml)', 'loreal-glycolic-bright-serum-30ml',
 (SELECT id FROM brands WHERE slug='loreal-paris'), (SELECT id FROM categories WHERE slug='skincare'),
 'Dermatologist-tested 1% glycolic acid serum targeting dark spots.',
 'Visibly brightens uneven skin tone and smooths surface dullness.',
 '{"Volume":"30 ml","KeyIngredient":"1% Glycolic Acid"}',
 599.00, 799.00, 25, 44, 4.45, 1180, 740, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1570194065650-d99fb4b38b15?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-HAR-001', 'Loreal Paris Hyaluron Moisture 72H Shampoo (340ml)', 'loreal-hyaluron-moisture-shampoo-340ml',
 (SELECT id FROM brands WHERE slug='loreal-paris'), (SELECT id FROM categories WHERE slug='haircare'),
 'Hyaluronic acid hydrating shampoo for dry, frizzy hair.',
 'Locks in 72-hour bounce and hydration without weighing hair down.',
 '{"Volume":"340 ml","HairType":"Dry & Dehydrated"}',
 349.00, 449.00, 22, 68, 4.50, 2190, 1520, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-HAR-002', 'Minimalist Maleic Bond Repair Complex 5% Hair Serum', 'minimalist-maleic-bond-repair-hair-serum',
 (SELECT id FROM brands WHERE slug='minimalist'), (SELECT id FROM categories WHERE slug='haircare'),
 'Pre-wash bond repair treatment with amino acids and argan oil.',
 'Repairs damaged disulfide hair bonds from heat styling and coloring.',
 '{"Volume":"100 ml","Actives":"5% Maleic Bond Repair"}',
 474.00, 499.00, 5, 53, 4.60, 890, 560, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1526947425960-945c6e72858f?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-MAK-001', 'Loreal Paris Infallible Matte Resistance Liquid Lipstick', 'loreal-infallible-matte-liquid-lipstick',
 (SELECT id FROM brands WHERE slug='loreal-paris'), (SELECT id FROM categories WHERE slug='makeup'),
 '16-hour transfer-proof matte lip color infused with hyaluronic acid.',
 'Weightless velvet-matte finish that resists smudging through coffee and meals.',
 '{"Finish":"Velvet Matte","Wear":"Up to 16 Hours","Size":"5 ml"}',
 749.00, 999.00, 25, 39, 4.55, 620, 410, FALSE, FALSE, TRUE, TRUE, 'New Arrival', 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-GRM-001', 'Philips BT3231/15 Smart Beard Trimmer (60 Min Runtime)', 'philips-bt3231-beard-trimmer',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='grooming'),
 'Lift & Trim Pro system with 20 lock-in length settings and titanium blades.',
 'Cordless fast USB charging trimmer with rounded skin-friendly tips.',
 '{"Runtime":"60 Minutes","Settings":"20 Length Settings (0.5-10mm)","Blades":"Self-Sharpening Titanium"}',
 1599.00, 2195.00, 27, 47, 4.55, 4320, 3100, TRUE, TRUE, FALSE, FALSE, 'Deal of the Day', '2 Years Philips Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1621607512214-68297480165e?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-GRM-002', 'Philips OneBlade Hybrid Trimmer & Shaver (QP1424)', 'philips-oneblade-hybrid-qp1424',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='grooming'),
 'Wet & dry hybrid styler that trims, edges, and shaves any beard length.',
 'Dual-sided blade moves 200x per second with skin glide coating.',
 '{"Use":"Wet & Dry","Battery":"USB Rechargeable","Combs":"2 Stubble Combs"}',
 1399.00, 1799.00, 22, 54, 4.65, 2980, 2150, FALSE, FALSE, TRUE, FALSE, 'Best Seller', '2 Years Philips Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=600&auto=format&fit=crop&q=80', TRUE),

-- BOOKS & STATIONERY
('BKS-PRG-001', 'Designing Data-Intensive Applications (Indian Edition)', 'designing-data-intensive-applications',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='programming-books'),
 'Martin Kleppmann''s definitive guide to scalable distributed systems.',
 'Covers replication, partitioning, batch/stream processing, and consensus algorithms in depth.',
 '{"Author":"Martin Kleppmann","Pages":"616 Pages","Format":"Paperback"}',
 1199.00, 1650.00, 27, 48, 4.95, 2140, 1420, TRUE, FALSE, TRUE, FALSE, 'Best Seller', 'N/A', '10-day print defect replacement',
 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-PRG-002', 'Clean Code: A Handbook of Agile Software Craftsmanship', 'clean-code-agile-software-craftsmanship',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='programming-books'),
 'Essential Java & OO principles for readable, maintainable software.',
 'Practical case studies on naming, functions, unit tests, and refactoring.',
 '{"Author":"Robert C. Martin","Pages":"464 Pages","Format":"Paperback"}',
 649.00, 899.00, 28, 63, 4.85, 1940, 1380, TRUE, TRUE, FALSE, FALSE, 'Best Seller', 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-PRG-003', 'System Design Interview — An Insider''s Guide (Vol 1)', 'system-design-interview-vol-1',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='programming-books'),
 'Step-by-step architecture walkthroughs for rate limiters, feeds, and caches.',
 'Trusted interview preparation guide for backend and full-stack engineers.',
 '{"Author":"Alex Xu","Pages":"322 Pages","Format":"Paperback"}',
 899.00, 1299.00, 31, 41, 4.80, 1520, 990, FALSE, FALSE, TRUE, FALSE, 'Trending', 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1497633762265-9d179a990aa6?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-FIC-001', 'The Midnight Library — Contemporary Fiction Paperback', 'the-midnight-library-paperback',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='fiction'),
 'Uplifting international bestseller exploring choices and parallel lives.',
 'Between life and death there is a library where every book offers a chance to try another life.',
 '{"Author":"Matt Haig","Pages":"304 Pages","Language":"English"}',
 399.00, 599.00, 33, 75, 4.65, 3120, 2200, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-FIC-002', 'The Palace of Illusions — Mythological Fiction', 'the-palace-of-illusions-fiction',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='fiction'),
 'Beloved retelling of the Mahabharata from Draupadi''s perspective.',
 'Rich lyrical storytelling set across ancient Indian courts and palaces.',
 '{"Author":"Chitra Banerjee Divakaruni","Pages":"384 Pages","Format":"Paperback"}',
 429.00, 550.00, 22, 52, 4.75, 1840, 1190, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-NON-001', 'Atomic Habits: Tiny Changes, Remarkable Results', 'atomic-habits-paperback',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='non-fiction'),
 'Proven framework for building good habits and breaking bad ones.',
 'Actionable behavioral psychology toolkit for daily productivity and focus.',
 '{"Author":"James Clear","Pages":"320 Pages","Format":"Paperback"}',
 479.00, 799.00, 40, 96, 4.90, 5840, 4500, TRUE, TRUE, TRUE, FALSE, 'Best Seller', 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-NON-002', 'The Psychology of Money (Indian Edition)', 'the-psychology-of-money',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='non-fiction'),
 'Timeless lessons on wealth, greed, and long-term financial clarity.',
 '19 short stories exploring how people think about saving, compounding, and risk.',
 '{"Author":"Morgan Housel","Pages":"252 Pages","Format":"Paperback"}',
 349.00, 499.00, 30, 88, 4.85, 4920, 3800, FALSE, FALSE, FALSE, FALSE, 'Best Seller', 'N/A', '10-day replacement',
 'https://images.unsplash.com/photo-1553729459-efe14ef6055d?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-NBK-001', 'Minimalist Lilac Linen A5 Dot-Grid Hardcover Notebook', 'lilac-linen-a5-dot-grid-notebook',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='notebooks'),
 '120 GSM bleed-resistant ivory paper with 192 numbered dot-grid pages.',
 'Lay-flat stitched binding with ribbon bookmark and expandable back pocket.',
 '{"Size":"A5 (14.8 x 21 cm)","Paper":"120 GSM Acid-Free","Pages":"192"}',
 449.00, 599.00, 25, 65, 4.70, 310, 220, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-OFC-001', 'Logitech Desk Mat Studio Series (Lavender Mist)', 'logitech-desk-mat-lavender',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='office-supplies'),
 'Spill-resistant cloth desk mat with anti-slip natural rubber base.',
 'Protects wooden desks while giving mice a smooth, quiet glide surface.',
 '{"Dimensions":"70 x 30 cm","Surface":"Recycled Polyester Spill-Proof"}',
 1495.00, 1995.00, 25, 34, 4.75, 420, 280, FALSE, FALSE, TRUE, TRUE, 'New Arrival', '1 Year Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1586075010923-2dd4570fb338?w=600&auto=format&fit=crop&q=80', TRUE),

-- SPORTS & FITNESS
('SPT-GYM-001', 'Boldfit Home Gym Adjustable Dumbbell Set (20 kg)', 'boldfit-adjustable-dumbbell-set-20kg',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='gym-equipment'),
 'Convertible 20 kg dumbbell & barbell kit with spin-lock collars.',
 'Includes floor-friendly PVC weight plates, anti-slip textured handles, and connecting rod.',
 '{"TotalWeight":"20 kg","Plates":"4x2.5kg, 4x1.5kg, 4x1kg","Connector":"Barbell Rod Included"}',
 2199.00, 3999.00, 45, 22, 4.45, 1120, 740, TRUE, TRUE, TRUE, FALSE, 'Deal of the Day', '6 Months Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-GYM-002', 'Boldfit Heavy Resistance Pull-Up & Workout Bands (Set of 3)', 'boldfit-resistance-bands-set-3',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='gym-equipment'),
 'Natural latex loop bands for strength training, mobility, and rehab.',
 'Color-coded progressive resistance levels (Light, Medium, Heavy) with carry pouch.',
 '{"Material":"100% Natural Latex","SetCount":"3 Resistance Levels"}',
 699.00, 1499.00, 53, 76, 4.55, 1890, 1340, FALSE, TRUE, FALSE, FALSE, 'Best Seller', '6 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1598289431512-b97b0917aff7?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-GYM-003', 'Boldfit Cast Iron Powder-Coated Kettlebell (8 kg)', 'boldfit-cast-iron-kettlebell-8kg',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='gym-equipment'),
 'Single-piece solid cast iron kettlebell with wide ergonomic grip.',
 'Flat machined base prevents wobbling during goblet squats and kettlebell swings.',
 '{"Weight":"8 kg","Material":"Solid Cast Iron","Finish":"Matte Powder Coat"}',
 1599.00, 2499.00, 36, 18, 4.65, 340, 210, FALSE, FALSE, FALSE, FALSE, NULL, '1 Year Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-ACC-001', 'Boldfit Speed Bearing Jump Rope (Adjustable Steel Cable)', 'boldfit-speed-jump-rope',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='fitness-accessories'),
 '360-degree ball bearing skipping rope with tangle-free coated steel wire.',
 'Quick-adjust screw mechanism fits heights up to 6 ft 4 in for HIIT cardio.',
 '{"Cable":"3m PVC-Coated Steel","Bearings":"Dual Ball Bearings"}',
 349.00, 799.00, 56, 120, 4.45, 2650, 1980, FALSE, FALSE, FALSE, FALSE, 'Best Seller', '3 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1518611012118-696072aa579a?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-ACC-002', 'Nike Brasilia 9.5 Medium Training Duffel Bag (60L)', 'nike-brasilia-training-duffel-60l',
 (SELECT id FROM brands WHERE slug='nike'), (SELECT id FROM categories WHERE slug='fitness-accessories'),
 'Spacious 60L gym duffel with separate ventilated shoe compartment.',
 'Coated water-resistant bottom keeps gear dry on locker-room floors.',
 '{"Capacity":"60 Liters","ShoePocket":"Ventilated Side Zip"}',
 2695.00, 3295.00, 18, 25, 4.70, 580, 360, FALSE, FALSE, TRUE, FALSE, NULL, '6 Months Warranty', '14-day returnable',
 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-YGA-001', 'Boldfit TPE Eco-Friendly Non-Slip Yoga Mat (6mm, Lilac)', 'boldfit-tpe-non-slip-yoga-mat-6mm',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='yoga-accessories'),
 'Dual-texture anti-skid 6mm cushioning mat with carry strap.',
 'Sweat-resistant closed-cell TPE supports joints during yoga, pilates, and stretching.',
 '{"Thickness":"6 mm","Material":"High-Density TPE","Dimensions":"183 x 61 cm"}',
 899.00, 1799.00, 50, 54, 4.55, 1430, 980, TRUE, TRUE, TRUE, TRUE, 'Deal of the Day', '6 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-YGA-002', 'Boldfit High-Density Cork Yoga Blocks (Set of 2)', 'boldfit-cork-yoga-blocks-2',
 (SELECT id FROM brands WHERE slug='boldfit'), (SELECT id FROM categories WHERE slug='yoga-accessories'),
 'Firm natural cork alignment blocks for deeper stretches and balance poses.',
 'Beveled edges provide comfortable grip without slipping during sweaty sessions.',
 '{"Material":"100% Natural Cork","SetCount":"2 Blocks","Weight":"750g each"}',
 799.00, 1299.00, 38, 30, 4.65, 290, 175, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=600&auto=format&fit=crop&q=80', TRUE),

-- TOYS & GAMES
('TOY-EDU-001', 'Funskool STEM Magnetic Building Tiles Kit (64 Pieces)', 'funskool-magnetic-building-tiles-64',
 (SELECT id FROM brands WHERE slug='funskool'), (SELECT id FROM categories WHERE slug='educational-toys'),
 'Translucent 3D magnetic geometry blocks for creative STEM play.',
 'Safe ultrasonic-welded ABS tiles helping kids aged 3+ learn spatial math and colors.',
 '{"Pieces":"64 Magnetic Tiles","AgeGroup":"3+ Years","Material":"BPA-Free ABS"}',
 1799.00, 2699.00, 33, 28, 4.75, 490, 310, FALSE, TRUE, FALSE, TRUE, 'New Arrival', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1587654780291-39c9404d746b?w=600&auto=format&fit=crop&q=80', TRUE),

('TOY-EDU-002', 'Funskool Junior Robotics & Circuit Explorer Kit', 'funskool-junior-circuit-explorer-kit',
 (SELECT id FROM brands WHERE slug='funskool'), (SELECT id FROM categories WHERE slug='educational-toys'),
 'Snap-together 30-project electronics and light science kit for ages 8+.',
 'No-solder snap circuits teaching switches, motors, and series/parallel logic safely.',
 '{"Projects":"30 Guided Experiments","AgeGroup":"8-14 Years"}',
 1499.00, 1999.00, 25, 19, 4.65, 215, 130, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=600&auto=format&fit=crop&q=80', TRUE),

('TOY-BRD-001', 'Funskool Strategy Magnetic Sheesham Chess Set (14-inch)', 'funskool-magnetic-wooden-chess-14in',
 (SELECT id FROM brands WHERE slug='funskool'), (SELECT id FROM categories WHERE slug='board-games'),
 'Handcrafted foldable wooden chess board with felt-lined piece storage.',
 'Staunton-styled weighted pieces with subtle magnets for travel and family nights.',
 '{"BoardSize":"14 x 14 inches","Material":"Sheesham Wood","Magnetic":"Yes"}',
 1299.00, 1999.00, 35, 36, 4.75, 620, 410, FALSE, FALSE, TRUE, TRUE, 'New Arrival', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1529699211952-734e80c4d42b?w=600&auto=format&fit=crop&q=80', TRUE),

('TOY-BRD-002', 'Funskool Classic Scotland Yard Family Strategy Board Game', 'funskool-scotland-yard-board-game',
 (SELECT id FROM brands WHERE slug='funskool'), (SELECT id FROM categories WHERE slug='board-games'),
 'Award-winning cooperative detective chase game for 2 to 6 players.',
 'Team up across London transit routes to track down Mr. X before turns run out.',
 '{"Players":"2-6 Players","AgeGroup":"8+ Years","PlayTime":"45 mins"}',
 849.00, 1099.00, 23, 44, 4.65, 780, 540, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1610890716171-6b1bb98ffd09?w=600&auto=format&fit=crop&q=80', TRUE),

-- GROCERY & DAILY ESSENTIALS
('GRC-BEV-001', 'Blue Tokai Attikan Estate Roasted Arabica Coffee (500g)', 'blue-tokai-attikan-estate-coffee-500g',
 (SELECT id FROM brands WHERE slug='blue-tokai'), (SELECT id FROM categories WHERE slug='beverages'),
 'Medium-dark roast 100% AA Chikmagalur Arabica with dark chocolate notes.',
 'Freshly roasted single-estate Indian specialty coffee ground for French press & pour-over.',
 '{"Weight":"500 g","Roast":"Medium-Dark","Origin":"Chikmagalur, Karnataka"}',
 590.00, 650.00, 9, 73, 4.85, 1620, 1180, TRUE, FALSE, TRUE, TRUE, 'Best Seller', 'N/A', 'Replaceable if seal broken',
 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=600&auto=format&fit=crop&q=80', TRUE),

('GRC-BEV-002', 'Blue Tokai Vienna Roast Cold Brew Bags (Pack of 10)', 'blue-tokai-vienna-cold-brew-10pk',
 (SELECT id FROM brands WHERE slug='blue-tokai'), (SELECT id FROM categories WHERE slug='beverages'),
 'No-equipment overnight steep bags for smooth, low-acidity iced coffee.',
 'Each easy-steep pouch brews 250ml of rich cocoa-toned cold brew.',
 '{"Count":"10 Steep Bags","Roast":"Dark Vienna Roast"}',
 440.00, 490.00, 10, 62, 4.70, 540, 380, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', 'Replaceable if damaged',
 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600&auto=format&fit=crop&q=80', TRUE),

('GRC-FOD-001', 'Fabindia Organic Himalayan Multiflora Raw Honey (500g)', 'fabindia-organic-raw-honey-500g',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='packaged-foods'),
 'Unprocessed NMR-tested wildflower honey harvested in Uttarakhand.',
 'Naturally rich in antioxidants with zero added sugar or artificial syrups.',
 '{"Weight":"500 g","Certification":"NPOP Organic","Packaging":"Glass Jar"}',
 495.00, 550.00, 10, 58, 4.70, 790, 520, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', 'Non-returnable food item',
 'https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=600&auto=format&fit=crop&q=80', TRUE),

('GRC-FOD-002', 'Blue Tokai Rolled Oats & Roasted Almond Granola (400g)', 'blue-tokai-almond-granola-400g',
 (SELECT id FROM brands WHERE slug='blue-tokai'), (SELECT id FROM categories WHERE slug='packaged-foods'),
 'Crunchy baked rolled oats sweetened naturally with jaggery and honey.',
 'High-fiber breakfast cluster packed with California almonds and pumpkin seeds.',
 '{"Weight":"400 g","Sweetener":"Organic Jaggery & Honey"}',
 399.00, 475.00, 16, 49, 4.55, 340, 215, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', 'Non-returnable food item',
 'https://images.unsplash.com/photo-1517673132405-a56a62b18caf?w=600&auto=format&fit=crop&q=80', TRUE),

('GRC-HSE-001', 'Milton Eco-Fresh Bamboo Microfiber Kitchen Towels (Pack of 6)', 'milton-bamboo-microfiber-towels-6pk',
 (SELECT id FROM brands WHERE slug='milton'), (SELECT id FROM categories WHERE slug='household-essentials'),
 'Lint-free ultra-absorbent reusable cleaning cloths for kitchen & glass.',
 'Machine-washable 350 GSM microfiber towels safe for stainless steel and induction tops.',
 '{"Count":"6 Towels (40x40 cm)","GSM":"350 GSM"}',
 399.00, 699.00, 43, 84, 4.50, 910, 640, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1583947215259-38e31be8751f?w=600&auto=format&fit=crop&q=80', TRUE),

-- ADDITIONAL REALISTIC PRODUCTS TO EXCEED 100+ CATALOGUE (17 MORE = 104 TOTAL)
('ELEC-PHN-005', 'OnePlus Nord CE 4 5G (8GB RAM, 128GB, Dark Chrome)', 'oneplus-nord-ce-4-128gb',
 (SELECT id FROM brands WHERE slug='oneplus'), (SELECT id FROM categories WHERE slug='smartphones'),
 'Snapdragon 7 Gen 3 mid-range 5G phone with 100W fast charging.',
 'Smooth 120Hz AMOLED display with Sony LYT-600 OIS camera and 5500 mAh battery.',
 '{"Chip":"Snapdragon 7 Gen 3","Charging":"100W SUPERVOOC","Storage":"128GB"}',
 24999.00, 26999.00, 7, 36, 4.45, 1180, 790, FALSE, FALSE, TRUE, FALSE, NULL, '1 Year OnePlus Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-LPT-004', 'Samsung Galaxy Book4 Intel Core i5 13th Gen (16GB, 512GB)', 'samsung-galaxy-book4-core-i5',
 (SELECT id FROM brands WHERE slug='samsung'), (SELECT id FROM categories WHERE slug='laptops'),
 'Slim all-metal 15.6-inch FHD laptop with RJ45, HDMI, and dual USB-C.',
 'Built for everyday productivity with Dolby Atmos speakers and Galaxy Quick Share.',
 '{"Processor":"Intel Core i5-1335U","RAM":"16GB","Storage":"512GB SSD","Weight":"1.55 kg"}',
 58990.00, 78990.00, 25, 11, 4.55, 420, 260, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '1 Year Samsung Warranty', '7-day replacement',
 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-AUD-005', 'boAt Rockerz 450 Pro Wireless On-Ear Headphones (70H)', 'boat-rockerz-450-pro-headphones',
 (SELECT id FROM brands WHERE slug='boat'), (SELECT id FROM categories WHERE slug='headphones'),
 '40mm dynamic drivers with 70-hour battery and ASAP Type-C fast charge.',
 'Lightweight padded earcups with dual Bluetooth + AUX connectivity.',
 '{"Driver":"40mm Dynamic","Playback":"70 Hours","Charging":"USB-C"}',
 1699.00, 3990.00, 57, 88, 4.25, 4100, 2950, FALSE, TRUE, FALSE, FALSE, NULL, '1 Year boAt Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-ACC-004', 'Logitech C920s Pro HD 1080p Webcam with Privacy Shutter', 'logitech-c920s-pro-hd-webcam',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='computer-accessories'),
 'Full HD 1080p glass-lens webcam with dual stereo mics and privacy cover.',
 'Automatic low-light correction for crisp remote standups and online classes.',
 '{"Resolution":"1080p 30fps","FieldOfView":"78 degrees","Privacy":"Flip Shutter"}',
 6495.00, 8495.00, 24, 29, 4.70, 910, 580, FALSE, FALSE, FALSE, FALSE, NULL, '1 Year Logitech Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=600&auto=format&fit=crop&q=80', TRUE),

('ELEC-GAM-003', 'Logitech G435 Lightspeed & Bluetooth Wireless Gaming Headset', 'logitech-g435-wireless-gaming-headset',
 (SELECT id FROM brands WHERE slug='logitech'), (SELECT id FROM categories WHERE slug='gaming-accessories'),
 'Ultra-lightweight 165g dual-wireless headset with beamforming mics.',
 'Connects via low-latency Lightspeed USB dongle or Bluetooth for PC & mobile gaming.',
 '{"Weight":"165 g","Battery":"18 Hours","Wireless":"Lightspeed + Bluetooth"}',
 6495.00, 7995.00, 19, 24, 4.60, 510, 320, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '2 Years Logitech Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1599669454699-248893623440?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-MEN-005', 'Allen Solly Solid Pique Cotton Polo T-Shirt (Lilac)', 'allen-solly-pique-polo-lilac',
 (SELECT id FROM brands WHERE slug='allen-solly'), (SELECT id FROM categories WHERE slug='mens-clothing'),
 '220 GSM breathable cotton pique polo with ribbed collar.',
 'Tailored regular fit ideal for casual Fridays and weekend brunches.',
 '{"Fabric":"100% Cotton Pique","Fit":"Regular Fit"}',
 899.00, 1499.00, 40, 72, 4.45, 980, 670, FALSE, TRUE, FALSE, FALSE, NULL, 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-WMN-004', 'Fabindia Handwoven Linen Blend Stole (Soft Lavender)', 'fabindia-linen-stole-lavender',
 (SELECT id FROM brands WHERE slug='fabindia'), (SELECT id FROM categories WHERE slug='womens-clothing'),
 'Lightweight breathable linen-cotton stole with delicate tassel edges.',
 'Versatile 200 x 70 cm wrap pairing effortlessly with kurtas or western wear.',
 '{"Material":"Linen-Cotton Blend","Dimensions":"200 x 70 cm"}',
 999.00, 1299.00, 23, 31, 4.70, 210, 145, FALSE, FALSE, FALSE, TRUE, 'New Arrival', 'N/A', '15-day returnable',
 'https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-SHO-004', 'Puma Softride Enzo Evo Men''s Slip-On Walking Shoes', 'puma-softride-enzo-evo-shoes',
 (SELECT id FROM brands WHERE slug='puma'), (SELECT id FROM categories WHERE slug='shoes'),
 'All-day Softride EVA cushioning with zoned rubber outsole traction.',
 'Slip-on knit collar design offering effortless comfort for daily walks.',
 '{"Midsole":"Softride EVA","Closure":"Slip-On Lace"}',
 3499.00, 6999.00, 50, 21, 4.50, 740, 480, FALSE, TRUE, FALSE, FALSE, 'Deal of the Day', '3 Months Warranty', '14-day size exchange',
 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-BAG-003', 'Puma Phase 22L Compact Everyday Gym & Daypack', 'puma-phase-22l-daypack',
 (SELECT id FROM brands WHERE slug='puma'), (SELECT id FROM categories WHERE slug='bags'),
 'Lightweight 22L two-way zip backpack with padded back panel.',
 'Compact everyday carry for campus, short commutes, and evening gym runs.',
 '{"Capacity":"22 Liters","Material":"Polyester"}',
 849.00, 1499.00, 43, 64, 4.40, 1890, 1400, FALSE, FALSE, FALSE, FALSE, NULL, '6 Months Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop&q=80', TRUE),

('FASH-ACC-002', 'Titan Genuine Full-Grain Leather Reversible Belt', 'titan-leather-reversible-belt',
 (SELECT id FROM brands WHERE slug='titan'), (SELECT id FROM categories WHERE slug='fashion-accessories'),
 'Black-to-brown twist-buckle reversible formal leather belt.',
 'Crafted from genuine full-grain leather with brushed nickel rotating buckle.',
 '{"Material":"100% Genuine Leather","Width":"35mm","Reversible":"Black / Brown"}',
 1199.00, 1699.00, 29, 43, 4.60, 520, 340, FALSE, FALSE, FALSE, FALSE, NULL, '1 Year Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1624222247344-550fb60583dc?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-CKW-003', 'Prestige Omega Select Plus Non-Stick Fry Pan (24cm)', 'prestige-omega-nonstick-fry-pan-24cm',
 (SELECT id FROM brands WHERE slug='prestige'), (SELECT id FROM categories WHERE slug='cookware'),
 'PFOA-free 3-layer Teflon coating with stay-cool Bakelite handle.',
 'Scratch-resistant and metal-spoon friendly everyday frying pan.',
 '{"Diameter":"24 cm","Coating":"PFOA-Free 3-Layer","Base":"Gas Stovetop"}',
 699.00, 1095.00, 36, 55, 4.45, 2940, 2100, FALSE, FALSE, FALSE, FALSE, NULL, '1 Year Prestige Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1584990347449-a2d4c2c044c9?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-APP-004', 'Philips GC1905 1440W Steam Iron with Spray Mist', 'philips-gc1905-steam-iron',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='kitchen-appliances'),
 'Linished aluminum soleplate with continuous 17g/min steam output.',
 'Heats up in seconds and glides smoothly over cotton, linen, and silk.',
 '{"Power":"1440 Watts","Steam":"17 g/min Continuous","Tank":"180 ml"}',
 1499.00, 2095.00, 28, 39, 4.50, 3810, 2750, FALSE, FALSE, FALSE, FALSE, NULL, '2 Years Philips Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=600&auto=format&fit=crop&q=80', TRUE),

('HOME-LGT-002', 'Wakefit Minimalist Matte White Metal Floor Lamp', 'wakefit-minimalist-floor-lamp',
 (SELECT id FROM brands WHERE slug='wakefit'), (SELECT id FROM categories WHERE slug='lighting'),
 '155cm standing reading lamp with linen drum shade and foot switch.',
 'Creates a calm reading corner beside sofas or study chairs.',
 '{"Height":"155 cm","BulbSocket":"E27 LED Included","Material":"Powder-Coated Steel"}',
 2799.00, 4299.00, 35, 14, 4.60, 280, 160, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '1 Year Warranty', '10-day replacement',
 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=600&auto=format&fit=crop&q=80', TRUE),

('BTY-SKN-005', 'Minimalist Vitamin C 10% + E + Ferulic Glow Serum (30ml)', 'minimalist-vitamin-c-10-serum',
 (SELECT id FROM brands WHERE slug='minimalist'), (SELECT id FROM categories WHERE slug='skincare'),
 'Stable Ethyl Ascorbic Acid serum for daily antioxidant radiance.',
 'Boosts skin luminosity and fades post-acne marks gently.',
 '{"Volume":"30 ml","Actives":"10% Ethyl Ascorbic Acid + 1% Ferulic"}',
 664.00, 699.00, 5, 79, 4.65, 2510, 1790, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', 'Non-returnable unless damaged',
 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&auto=format&fit=crop&q=80', TRUE),

('BKS-NBK-002', 'OReilly Tech Classic Hardcover Engineering Journal', 'oreilly-hardcover-engineering-journal',
 (SELECT id FROM brands WHERE slug='oreilly'), (SELECT id FROM categories WHERE slug='notebooks'),
 '100 GSM grid architecture notebook for system diagrams and sprint notes.',
 'Stitched Smyth-sewn binding that opens completely flat on any desk.',
 '{"Size":"B5","Paper":"100 GSM Cream Grid","Pages":"200"}',
 549.00, 749.00, 27, 45, 4.75, 195, 120, FALSE, FALSE, FALSE, FALSE, NULL, 'N/A', '10-day returnable',
 'https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=600&auto=format&fit=crop&q=80', TRUE),

('SPT-ACC-003', 'Milton Pro Steel Gym Shaker Bottle (750ml, Lilac)', 'milton-steel-gym-shaker-750ml',
 (SELECT id FROM brands WHERE slug='milton'), (SELECT id FROM categories WHERE slug='fitness-accessories'),
 'Leakproof SS 304 protein shaker with stainless blending ball.',
 'Odor-free brushed steel construction with measurement markings inside.',
 '{"Capacity":"750 ml","Material":"304 Stainless Steel"}',
 649.00, 899.00, 28, 67, 4.55, 810, 540, FALSE, FALSE, FALSE, TRUE, 'New Arrival', '1 Year Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=600&auto=format&fit=crop&q=80', TRUE),

('GRC-HSE-002', 'Philips Daily Water Filter Pitcher (2.6L + Micro X-Clean)', 'philips-water-filter-pitcher-26l',
 (SELECT id FROM brands WHERE slug='philips'), (SELECT id FROM categories WHERE slug='household-essentials'),
 '4-stage activated carbon pitcher reducing chlorine, limescale, and microplastics.',
 'Fits neatly inside refrigerator doors with digital cartridge timer.',
 '{"Capacity":"2.6 Liters","FilterLife":"100 Liters / 30 Days"}',
 1799.00, 2495.00, 28, 0, 4.45, 430, 290, FALSE, FALSE, FALSE, FALSE, NULL, '1 Year Warranty', '10-day returnable',
 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=600&auto=format&fit=crop&q=80', TRUE);

-- 5. PRODUCT GALLERY IMAGES (Multi-image gallery entries for featured & key products)
INSERT INTO product_images (product_id, image_url, alt_text, sort_order, is_primary) VALUES
((SELECT id FROM products WHERE sku='ELEC-AUD-001'), 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&auto=format&fit=crop&q=80', 'Sony WH-1000XM5 Front View', 0, TRUE),
((SELECT id FROM products WHERE sku='ELEC-AUD-001'), 'https://images.unsplash.com/photo-1583394838336-acd977736f90?w=800&auto=format&fit=crop&q=80', 'Sony WH-1000XM5 Side Profile', 1, FALSE),
((SELECT id FROM products WHERE sku='ELEC-LPT-001'), 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop&q=80', 'MacBook Air M3 Studio View', 0, TRUE),
((SELECT id FROM products WHERE sku='ELEC-LPT-001'), 'https://images.unsplash.com/photo-1611186871348-b1ce696e52c9?w=800&auto=format&fit=crop&q=80', 'MacBook Air M3 Open Workspace', 1, FALSE),
((SELECT id FROM products WHERE sku='ELEC-PHN-001'), 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&auto=format&fit=crop&q=80', 'iPhone 15 Front Display', 0, TRUE),
((SELECT id FROM products WHERE sku='ELEC-PHN-001'), 'https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=800&auto=format&fit=crop&q=80', 'iPhone 15 Camera Module', 1, FALSE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&auto=format&fit=crop&q=80', 'Nike Revolution 7 Side View', 0, TRUE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'https://images.unsplash.com/photo-1549298916-b41d501d3772?w=800&auto=format&fit=crop&q=80', 'Nike Running Pair', 1, FALSE),
((SELECT id FROM products WHERE sku='HOME-APP-001'), 'https://images.unsplash.com/photo-1570222094114-d054a817e56b?w=800&auto=format&fit=crop&q=80', 'Prestige Iris Plus Mixer Grinder', 0, TRUE),
((SELECT id FROM products WHERE sku='SPT-YGA-001'), 'https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=800&auto=format&fit=crop&q=80', 'Boldfit TPE Yoga Mat', 0, TRUE);

-- 6. PRODUCT VARIANTS (Colors & Sizes)
INSERT INTO product_variants (product_id, variant_sku, color, size, price_override, stock_quantity, active) VALUES
((SELECT id FROM products WHERE sku='ELEC-AUD-001'), 'ELEC-AUD-001-BLK', 'Midnight Black', NULL, NULL, 10, TRUE),
((SELECT id FROM products WHERE sku='ELEC-AUD-001'), 'ELEC-AUD-001-SLV', 'Platinum Silver', NULL, NULL, 5, TRUE),
((SELECT id FROM products WHERE sku='ELEC-AUD-001'), 'ELEC-AUD-001-PNK', 'Smoky Pink', NULL, NULL, 3, TRUE),
((SELECT id FROM products WHERE sku='ELEC-LPT-001'), 'ELEC-LPT-001-MDN', 'Midnight', '256GB SSD', NULL, 8, TRUE),
((SELECT id FROM products WHERE sku='ELEC-LPT-001'), 'ELEC-LPT-001-STR', 'Starlight', '256GB SSD', NULL, 6, TRUE),
((SELECT id FROM products WHERE sku='ELEC-PHN-002'), 'ELEC-PHN-002-ONYX', 'Onyx Black', '256GB', NULL, 12, TRUE),
((SELECT id FROM products WHERE sku='ELEC-PHN-002'), 'ELEC-PHN-002-VLT', 'Cobalt Violet', '256GB', NULL, 7, TRUE),
((SELECT id FROM products WHERE sku='FASH-MEN-001'), 'FASH-MEN-001-S-LAV', 'Soft Lilac', 'S', NULL, 10, TRUE),
((SELECT id FROM products WHERE sku='FASH-MEN-001'), 'FASH-MEN-001-M-LAV', 'Soft Lilac', 'M', NULL, 14, TRUE),
((SELECT id FROM products WHERE sku='FASH-MEN-001'), 'FASH-MEN-001-L-LAV', 'Soft Lilac', 'L', NULL, 12, TRUE),
((SELECT id FROM products WHERE sku='FASH-MEN-001'), 'FASH-MEN-001-XL-IVR', 'Ivory', 'XL', NULL, 6, TRUE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'FASH-SHO-001-UK7', 'Crimson Red', 'UK 7', NULL, 7, TRUE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'FASH-SHO-001-UK8', 'Crimson Red', 'UK 8', NULL, 10, TRUE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'FASH-SHO-001-UK9', 'Obsidian', 'UK 9', NULL, 8, TRUE),
((SELECT id FROM products WHERE sku='FASH-SHO-001'), 'FASH-SHO-001-UK10', 'Obsidian', 'UK 10', NULL, 4, TRUE),
((SELECT id FROM products WHERE sku='SPT-YGA-001'), 'SPT-YGA-001-LIL', 'Lavender Mist', '6mm', NULL, 34, TRUE),
((SELECT id FROM products WHERE sku='SPT-YGA-001'), 'SPT-YGA-001-CHR', 'Charcoal', '6mm', NULL, 20, TRUE);

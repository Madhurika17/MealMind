-- Dietary fibre (grams per serving), optional: NULL means "not available".
ALTER TABLE foods ADD COLUMN fibre DECIMAL(10,2) NULL;

-- Nutrition snapshot on logged items, like protein/carbohydrates/fat.
ALTER TABLE meal_items ADD COLUMN fibre DECIMAL(10,2) NULL;

-- Approximate fibre per serving for the V2/V3 foods (same serving_unit/serving_quantity as their other values).
UPDATE foods SET fibre = 2.00 WHERE name = 'Roti';
UPDATE foods SET fibre = 0.40 WHERE name = 'Rice, cooked';
UPDATE foods SET fibre = 0.00 WHERE name IN ('Paneer', 'Milk', 'Curd', 'Egg', 'Cooking Oil');
UPDATE foods SET fibre = 3.10 WHERE name = 'Banana';
UPDATE foods SET fibre = 4.40 WHERE name = 'Apple';
UPDATE foods SET fibre = 4.00 WHERE name = 'Dal, cooked';
UPDATE foods SET fibre = 2.20 WHERE name = 'Potato';
UPDATE foods SET fibre = 1.20 WHERE name = 'Tomato';
UPDATE foods SET fibre = 1.70 WHERE name = 'Onion';

UPDATE foods SET fibre = 2.50 WHERE name = 'Plain Paratha';
UPDATE foods SET fibre = 3.50 WHERE name = 'Aloo Paratha';
UPDATE foods SET fibre = 2.00 WHERE name = 'Phulka (no ghee)';
UPDATE foods SET fibre = 1.00 WHERE name = 'Puri';
UPDATE foods SET fibre = 1.80 WHERE name = 'Brown Rice, cooked';
UPDATE foods SET fibre = 0.80 WHERE name = 'Jeera Rice';
UPDATE foods SET fibre = 2.50 WHERE name = 'Vegetable Pulao';
UPDATE foods SET fibre = 1.50 WHERE name = 'Chicken Biryani';
UPDATE foods SET fibre = 0.60 WHERE name = 'Idli';
UPDATE foods SET fibre = 3.00 WHERE name = 'Masala Dosa';
UPDATE foods SET fibre = 1.50 WHERE name = 'Medu Vada';
UPDATE foods SET fibre = 2.00 WHERE name = 'Poha';
UPDATE foods SET fibre = 2.50 WHERE name = 'Upma';
UPDATE foods SET fibre = 2.50 WHERE name = 'Besan Chilla';
UPDATE foods SET fibre = 5.00 WHERE name = 'Dal Tadka';
UPDATE foods SET fibre = 6.00 WHERE name = 'Dal Makhani';
UPDATE foods SET fibre = 8.00 WHERE name IN ('Rajma Masala', 'Chole Masala');
UPDATE foods SET fibre = 4.00 WHERE name IN ('Sambar', 'Bhindi Masala');
UPDATE foods SET fibre = 1.50 WHERE name IN ('Paneer Bhurji', 'Egg Curry', 'Chicken Curry');
UPDATE foods SET fibre = 3.00 WHERE name = 'Palak Paneer';
UPDATE foods SET fibre = 2.00 WHERE name IN ('Paneer Butter Masala', 'Samosa');
UPDATE foods SET fibre = 3.50 WHERE name = 'Aloo Gobi';
UPDATE foods SET fibre = 4.50 WHERE name = 'Mixed Vegetable Curry';
UPDATE foods SET fibre = 0.00 WHERE name IN ('Toned Milk', 'Full Cream Milk', 'Masala Chai (with sugar)',
    'Filter Coffee (with sugar)', 'Sweet Lassi', 'Buttermilk (Chaas)', 'Ghee');
UPDATE foods SET fibre = 0.50 WHERE name IN ('Masala Omelette (2 eggs)', 'Tandoori Chicken');
UPDATE foods SET fibre = 1.00 WHERE name = 'Fish Curry';
UPDATE foods SET fibre = 5.00 WHERE name = 'Roasted Chana';
UPDATE foods SET fibre = 1.60 WHERE name = 'Mango';

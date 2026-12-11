-- Common Indian foods and home-style dishes, in typical household portions.
-- Values are approximate estimates per serving for product testing, not clinical nutrition advice.
--
-- Nutrition is calculated as (logged quantity / serving_quantity) * value, so serving_unit is the
-- portion label and serving_quantity is how many of that unit the values describe.
-- Units follow the V2 convention: piece, bowl (~200 g cooked dish unless noted), cup (~200 ml), g, tbsp.
--
-- Foods already seeded in V2 (Roti, Rice cooked, Paneer, Milk, Curd, Egg, Banana, Apple, Dal cooked)
-- are intentionally not repeated. IDs are auto-assigned because foods can also be created via the API.

INSERT INTO foods (name, category, serving_unit, serving_quantity, calories, protein, carbohydrates, fat, source) VALUES
    -- Breads and rice
    ('Plain Paratha',            'Bread',     'piece',   1.00, 180.00,  4.50,  26.00,  6.50, 'MealMind V3 estimates'),
    ('Aloo Paratha',             'Bread',     'piece',   1.00, 260.00,  5.50,  36.00, 10.50, 'MealMind V3 estimates'),
    ('Phulka (no ghee)',         'Bread',     'piece',   1.00,  85.00,  3.00,  17.50,  0.40, 'MealMind V3 estimates'),
    ('Puri',                     'Bread',     'piece',   1.00, 100.00,  1.80,  11.00,  5.50, 'MealMind V3 estimates'),
    ('Brown Rice, cooked',       'Rice',      'g',     100.00, 112.00,  2.60,  23.50,  0.90, 'MealMind V3 estimates'),
    ('Jeera Rice',               'Rice',      'bowl',    1.00, 230.00,  4.00,  40.00,  6.00, 'MealMind V3 estimates'),
    ('Vegetable Pulao',          'Rice',      'bowl',    1.00, 290.00,  6.00,  46.00,  9.00, 'MealMind V3 estimates'),
    ('Chicken Biryani',          'Rice',      'bowl',    1.00, 420.00, 20.00,  50.00, 15.00, 'MealMind V3 estimates'),

    -- Breakfast
    ('Idli',                     'Breakfast', 'piece',   1.00,  58.00,  2.00,  12.00,  0.20, 'MealMind V3 estimates'),
    ('Masala Dosa',              'Breakfast', 'piece',   1.00, 350.00,  7.00,  50.00, 13.00, 'MealMind V3 estimates'),
    ('Medu Vada',                'Breakfast', 'piece',   1.00, 135.00,  4.00,  13.00,  7.50, 'MealMind V3 estimates'),
    ('Poha',                     'Breakfast', 'bowl',    1.00, 250.00,  4.50,  42.00,  7.00, 'MealMind V3 estimates'),
    ('Upma',                     'Breakfast', 'bowl',    1.00, 260.00,  6.00,  38.00,  9.00, 'MealMind V3 estimates'),
    ('Besan Chilla',             'Breakfast', 'piece',   1.00, 140.00,  7.00,  16.00,  5.00, 'MealMind V3 estimates'),

    -- Dals and legumes
    ('Dal Tadka',                'Dal',       'bowl',    1.00, 200.00, 10.00,  26.00,  6.50, 'MealMind V3 estimates'),
    ('Dal Makhani',              'Dal',       'bowl',    1.00, 330.00, 12.00,  30.00, 18.00, 'MealMind V3 estimates'),
    ('Rajma Masala',             'Dal',       'bowl',    1.00, 240.00, 11.00,  32.00,  7.50, 'MealMind V3 estimates'),
    ('Chole Masala',             'Dal',       'bowl',    1.00, 280.00, 11.00,  36.00, 10.00, 'MealMind V3 estimates'),
    ('Sambar',                   'Dal',       'bowl',    1.00, 140.00,  6.00,  20.00,  4.00, 'MealMind V3 estimates'),

    -- Vegetable and paneer curries (bowl ~150 g for dry sabzis, ~200 g for gravies)
    ('Paneer Bhurji',            'Curry',     'bowl',    1.00, 330.00, 18.00,   8.00, 25.00, 'MealMind V3 estimates'),
    ('Palak Paneer',             'Curry',     'bowl',    1.00, 290.00, 14.00,  10.00, 21.00, 'MealMind V3 estimates'),
    ('Paneer Butter Masala',     'Curry',     'bowl',    1.00, 400.00, 15.00,  14.00, 32.00, 'MealMind V3 estimates'),
    ('Aloo Gobi',                'Curry',     'bowl',    1.00, 160.00,  3.50,  18.00,  8.50, 'MealMind V3 estimates'),
    ('Bhindi Masala',            'Curry',     'bowl',    1.00, 150.00,  3.00,  12.00, 10.00, 'MealMind V3 estimates'),
    ('Mixed Vegetable Curry',    'Curry',     'bowl',    1.00, 170.00,  4.50,  17.00,  9.50, 'MealMind V3 estimates'),

    -- Dairy and beverages
    ('Toned Milk',               'Dairy',     'cup',     1.00, 116.00,  6.20,   9.40,  6.00, 'MealMind V3 estimates'),
    ('Full Cream Milk',          'Dairy',     'cup',     1.00, 178.00,  6.40,   9.60, 12.60, 'MealMind V3 estimates'),
    ('Masala Chai (with sugar)', 'Beverage',  'cup',     1.00,  90.00,  2.50,  13.00,  3.00, 'MealMind V3 estimates'),
    ('Filter Coffee (with sugar)','Beverage', 'cup',     1.00,  83.00,  2.50,  11.00,  3.20, 'MealMind V3 estimates'),
    ('Sweet Lassi',              'Beverage',  'cup',     1.00, 220.00,  7.00,  34.00,  6.00, 'MealMind V3 estimates'),
    ('Buttermilk (Chaas)',       'Beverage',  'cup',     1.00,  45.00,  2.50,   4.00,  2.00, 'MealMind V3 estimates'),
    ('Ghee',                     'Fat',       'tbsp',    1.00, 117.00,  0.00,   0.00, 13.00, 'MealMind V3 estimates'),

    -- Eggs, chicken and fish
    ('Masala Omelette (2 eggs)', 'Protein',   'piece',   1.00, 200.00, 13.00,   3.00, 15.00, 'MealMind V3 estimates'),
    ('Egg Curry',                'Protein',   'bowl',    1.00, 280.00, 14.00,   9.00, 21.00, 'MealMind V3 estimates'),
    ('Chicken Curry',            'Protein',   'bowl',    1.00, 300.00, 25.00,   8.00, 19.00, 'MealMind V3 estimates'),
    ('Tandoori Chicken',         'Protein',   'g',     100.00, 165.00, 25.00,   3.00,  6.00, 'MealMind V3 estimates'),
    ('Fish Curry',               'Protein',   'bowl',    1.00, 250.00, 22.00,   7.00, 15.00, 'MealMind V3 estimates'),

    -- Snacks and fruit
    ('Samosa',                   'Snack',     'piece',   1.00, 250.00,  4.00,  28.00, 14.00, 'MealMind V3 estimates'),
    ('Roasted Chana',            'Snack',     'g',      30.00, 110.00,  6.00,  17.00,  1.80, 'MealMind V3 estimates'),
    ('Mango',                    'Fruit',     'g',     100.00,  60.00,  0.80,  15.00,  0.40, 'MealMind V3 estimates');

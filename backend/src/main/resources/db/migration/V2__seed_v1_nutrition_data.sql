-- Curated V1 nutrition data for common Indian foods and recipes.
-- Values are approximate estimates for initial product testing, not clinical nutrition advice.

INSERT INTO foods (id, name, category, serving_unit, serving_quantity, calories, protein, carbohydrates, fat, source) VALUES
    (1, 'Roti', 'Grain', 'piece', 1.00, 120.00, 3.60, 22.00, 3.70, 'MealMind V1 estimates'),
    (2, 'Rice, cooked', 'Grain', 'g', 100.00, 130.00, 2.70, 28.00, 0.30, 'MealMind V1 estimates'),
    (3, 'Paneer', 'Dairy', 'g', 100.00, 265.00, 18.30, 1.20, 20.80, 'MealMind V1 estimates'),
    (4, 'Milk', 'Dairy', 'ml', 100.00, 61.00, 3.20, 4.80, 3.30, 'MealMind V1 estimates'),
    (5, 'Curd', 'Dairy', 'g', 100.00, 61.00, 3.50, 4.70, 3.30, 'MealMind V1 estimates'),
    (6, 'Egg', 'Protein', 'piece', 1.00, 72.00, 6.30, 0.40, 4.80, 'MealMind V1 estimates'),
    (7, 'Banana', 'Fruit', 'piece', 1.00, 105.00, 1.30, 27.00, 0.40, 'MealMind V1 estimates'),
    (8, 'Apple', 'Fruit', 'piece', 1.00, 95.00, 0.50, 25.00, 0.30, 'MealMind V1 estimates'),
    (9, 'Dal, cooked', 'Legume', 'g', 100.00, 116.00, 9.00, 20.00, 0.40, 'MealMind V1 estimates'),
    (10, 'Potato', 'Vegetable', 'g', 100.00, 77.00, 2.00, 17.00, 0.10, 'MealMind V1 estimates'),
    (11, 'Tomato', 'Vegetable', 'g', 100.00, 18.00, 0.90, 3.90, 0.20, 'MealMind V1 estimates'),
    (12, 'Onion', 'Vegetable', 'g', 100.00, 40.00, 1.10, 9.30, 0.10, 'MealMind V1 estimates'),
    (13, 'Cooking Oil', 'Fat', 'g', 10.00, 90.00, 0.00, 0.00, 10.00, 'MealMind V1 estimates');

INSERT INTO recipes (id, name, description, servings, instructions, source) VALUES
    (1, 'Paneer Sabji', 'Simple paneer tomato-onion curry.', 2.00, 'Cook onion and tomato with oil, then add paneer and spices.', 'MealMind V1 estimates'),
    (2, 'Dal Tadka', 'Cooked dal finished with a tomato-onion tadka.', 2.00, 'Prepare dal and finish with onion, tomato, oil, and spices.', 'MealMind V1 estimates'),
    (3, 'Aloo Sabji', 'Simple potato tomato-onion curry.', 2.00, 'Cook potato with onion, tomato, oil, and spices.', 'MealMind V1 estimates');

INSERT INTO recipe_ingredients (id, recipe_id, food_id, quantity, unit) VALUES
    (1, 1, 3, 200.00, 'g'),
    (2, 1, 11, 150.00, 'g'),
    (3, 1, 12, 75.00, 'g'),
    (4, 1, 13, 20.00, 'g'),
    (5, 2, 9, 300.00, 'g'),
    (6, 2, 11, 100.00, 'g'),
    (7, 2, 12, 50.00, 'g'),
    (8, 2, 13, 15.00, 'g'),
    (9, 3, 10, 300.00, 'g'),
    (10, 3, 11, 100.00, 'g'),
    (11, 3, 12, 75.00, 'g'),
    (12, 3, 13, 20.00, 'g');

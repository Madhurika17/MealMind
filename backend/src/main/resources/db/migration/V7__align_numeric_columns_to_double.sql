-- Align numeric columns with the JPA entities, which use java.lang.Double.
--
-- V1 created these as DECIMAL, but Hibernate schema validation expects DOUBLE for Double fields.
-- Databases that were originally created by Hibernate already have DOUBLE here (no-op for them);
-- databases built only from migrations (e.g. a fresh production database) are converted.
-- DECIMAL -> DOUBLE is lossless for these values.

ALTER TABLE user_profiles MODIFY COLUMN height_cm DOUBLE NULL;
ALTER TABLE user_profiles MODIFY COLUMN weight_kg DOUBLE NULL;
ALTER TABLE user_profiles MODIFY COLUMN daily_calorie_target DOUBLE NULL;

ALTER TABLE foods MODIFY COLUMN serving_quantity DOUBLE NULL;
ALTER TABLE foods MODIFY COLUMN calories DOUBLE NULL;
ALTER TABLE foods MODIFY COLUMN protein DOUBLE NULL;
ALTER TABLE foods MODIFY COLUMN carbohydrates DOUBLE NULL;
ALTER TABLE foods MODIFY COLUMN fat DOUBLE NULL;
ALTER TABLE foods MODIFY COLUMN fibre DOUBLE NULL;

ALTER TABLE recipes MODIFY COLUMN servings DOUBLE NULL;
ALTER TABLE recipe_ingredients MODIFY COLUMN quantity DOUBLE NOT NULL;

ALTER TABLE meals MODIFY COLUMN total_calories DOUBLE NULL;

ALTER TABLE meal_items MODIFY COLUMN quantity DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN estimated_grams DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN calories DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN protein DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN carbohydrates DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN fat DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN fibre DOUBLE NULL;
ALTER TABLE meal_items MODIFY COLUMN confidence_score DOUBLE NULL;

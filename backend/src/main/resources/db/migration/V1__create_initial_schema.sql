CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
);

CREATE TABLE user_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    age INT,
    height_cm DECIMAL(5,2),
    weight_kg DECIMAL(5,2),
    activity_level VARCHAR(30),
    diet_preference VARCHAR(50),
    daily_calorie_target DECIMAL(7,2),

    PRIMARY KEY (id),
    UNIQUE KEY uk_user_profiles_user_id (user_id),

    CONSTRAINT fk_user_profiles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

CREATE TABLE foods (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    serving_unit VARCHAR(50),
    serving_quantity DECIMAL(10,2),
    calories DECIMAL(10,2),
    protein DECIMAL(10,2),
    carbohydrates DECIMAL(10,2),
    fat DECIMAL(10,2),
    source VARCHAR(255),

    PRIMARY KEY (id)
);

CREATE TABLE recipes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    servings DECIMAL(10,2),
    instructions TEXT,
    source VARCHAR(255),

    PRIMARY KEY (id)
);

CREATE TABLE recipe_ingredients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    food_id BIGINT NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    unit VARCHAR(50),

    PRIMARY KEY (id),

    CONSTRAINT fk_recipe_ingredients_recipe
        FOREIGN KEY (recipe_id)
        REFERENCES recipes(id),

    CONSTRAINT fk_recipe_ingredients_food
        FOREIGN KEY (food_id)
        REFERENCES foods(id)
);

CREATE TABLE meals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    meal_type VARCHAR(30),
    meal_date DATE NOT NULL,
    input_type VARCHAR(30) NOT NULL,
    raw_input TEXT,
    total_calories DECIMAL(10,2),
    created_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_meals_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

CREATE TABLE meal_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    meal_id BIGINT NOT NULL,
    food_id BIGINT,
    recipe_id BIGINT,
    description VARCHAR(255),
    quantity DECIMAL(10,2),
    unit VARCHAR(50),
    estimated_grams DECIMAL(10,2),
    calories DECIMAL(10,2),
    protein DECIMAL(10,2),
    carbohydrates DECIMAL(10,2),
    fat DECIMAL(10,2),
    confidence_score DECIMAL(5,4),

    PRIMARY KEY (id),

    CONSTRAINT fk_meal_items_meal
        FOREIGN KEY (meal_id)
        REFERENCES meals(id),

    CONSTRAINT fk_meal_items_food
        FOREIGN KEY (food_id)
        REFERENCES foods(id),

    CONSTRAINT fk_meal_items_recipe
        FOREIGN KEY (recipe_id)
        REFERENCES recipes(id)
);
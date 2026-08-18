package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.mealmind.backend.entity.Food;
import com.mealmind.backend.entity.Recipe;
import com.mealmind.backend.entity.RecipeIngredient;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecipeNutritionServiceTest {

    private final RecipeNutritionService recipeNutritionService = new RecipeNutritionService(null, null);

    @Test
    void calculatesNutritionPerServingFromIngredientQuantities() {
        var food = new Food(
        "Paneer", "Dairy", "g", 100.0, 200.0,
        10.0, 20.0, 30.0, "Test data");
        var recipe = new Recipe("Paneer Sabji", null, 2.0, null, "Test data");
        var ingredient = new RecipeIngredient(recipe, food, 100.0, "g");

        var nutrition = recipeNutritionService.calculatePerServing(List.of(ingredient), recipe.getServings());

        assertThat(nutrition.calories()).isEqualTo(100.00);
        assertThat(nutrition.protein()).isEqualTo(5.00);
        assertThat(nutrition.carbohydrates()).isEqualTo(10.00);
        assertThat(nutrition.fat()).isEqualTo(15.00);
    }
}

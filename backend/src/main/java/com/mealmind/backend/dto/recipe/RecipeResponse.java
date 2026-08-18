package com.mealmind.backend.dto.recipe;

import java.util.List;

public record RecipeResponse(
        Long id,
        String name,
        String description,
        Double servings,
        String instructions,
        String source,
        List<RecipeIngredientResponse> ingredients,
        RecipeNutritionResponse nutritionPerServing) {
}

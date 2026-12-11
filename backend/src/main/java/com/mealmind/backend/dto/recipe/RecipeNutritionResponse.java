package com.mealmind.backend.dto.recipe;


public record RecipeNutritionResponse(
        Double calories,
        Double protein,
        Double carbohydrates,
        Double fat,
        Double fibre) {
}

package com.mealmind.backend.dto.meal;

public record MealItemResponse(
        Long id,
        Long foodId,
        String foodName,
        Long recipeId,
        String recipeName,
        String description,
        Double quantity,
        String unit,
        Double estimatedGrams,
        Double calories,
        Double protein,
        Double carbohydrates,
        Double fat,
        Double fibre,
        Double confidenceScore
) {
}
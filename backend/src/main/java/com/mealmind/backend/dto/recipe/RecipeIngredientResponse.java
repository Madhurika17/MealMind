package com.mealmind.backend.dto.recipe;


public record RecipeIngredientResponse(
        Long id,
        Long foodId,
        String foodName,
        Double quantity,
        String unit) {
}

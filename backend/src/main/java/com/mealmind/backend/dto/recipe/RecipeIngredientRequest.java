package com.mealmind.backend.dto.recipe;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecipeIngredientRequest(
        @NotNull(message = "Food ID is required")
        Long foodId,

        @NotNull(message = "Ingredient quantity is required")
        @DecimalMin(value = "0.01", message = "Ingredient quantity must be positive")
        Double quantity,

        @NotBlank(message = "Ingredient unit is required")
        @Size(max = 50, message = "Ingredient unit must not exceed 50 characters")
        String unit) {
}

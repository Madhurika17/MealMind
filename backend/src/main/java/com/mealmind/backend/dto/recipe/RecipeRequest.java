package com.mealmind.backend.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RecipeRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,

        String description,

        @NotNull(message = "Servings are required")
        @DecimalMin(value = "0.01", message = "Servings must be positive")
        Double servings,

        String instructions,

        @Size(max = 255, message = "Source must not exceed 255 characters")
        String source,

        @NotEmpty(message = "At least one ingredient is required")
        List<@Valid RecipeIngredientRequest> ingredients) {
}

package com.mealmind.backend.dto.meal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MealItemRequest(
        Long foodId,
        Long recipeId,

        @NotNull
        @Positive
        Double quantity,

        String unit
) {

    @AssertTrue(message = "Exactly one of foodId or recipeId must be provided")
    public boolean hasExactlyOneSource() {
        return (foodId != null) ^ (recipeId != null);
    }
}
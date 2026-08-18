package com.mealmind.backend.dto.meal;

import com.mealmind.backend.entity.InputType;
import com.mealmind.backend.entity.MealType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record MealRequest(
        @NotNull
        MealType mealType,

        @NotNull
        LocalDate mealDate,

        @NotNull
        InputType inputType,

        String rawInput,

        @NotEmpty
        List<@Valid MealItemRequest> items
) {
    
}
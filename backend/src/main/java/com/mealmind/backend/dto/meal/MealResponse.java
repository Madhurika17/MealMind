package com.mealmind.backend.dto.meal;

import com.mealmind.backend.entity.InputType;
import com.mealmind.backend.entity.MealType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MealResponse(
        Long id,
        MealType mealType,
        LocalDate mealDate,
        InputType inputType,
        String rawInput,
        Double totalCalories,
        LocalDateTime createdAt,
        List<MealItemResponse> items
) {
}
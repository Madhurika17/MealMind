package com.mealmind.backend.dto.nutrition;

import java.time.LocalDate;

public record DailyNutritionResponse(LocalDate date, Double totalCalories, Double protein, Double carbohydrates, Double fat,
        Double fibre
) {
    
}
package com.mealmind.backend.dto.food;


public record FoodResponse(
        Long id,
        String name,
        String category,
        String servingUnit,
        Double servingQuantity,
        Double calories,
        Double protein,
        Double carbohydrates,
        Double fat,
        String source,
        Double fibre) {
}

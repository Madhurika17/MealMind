package com.mealmind.backend.dto.food;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FoodRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,

        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @NotBlank(message = "Serving unit is required")
        @Size(max = 50, message = "Serving unit must not exceed 50 characters")
        String servingUnit,

        @NotNull(message = "Serving quantity is required")
        @DecimalMin(value = "0.01", message = "Serving quantity must be positive")
        Double servingQuantity,

        @NotNull(message = "Calories are required")
        @DecimalMin(value = "0.0", message = "Calories must not be negative")
        Double calories,

        @NotNull(message = "Protein is required")
        @DecimalMin(value = "0.0", message = "Protein must not be negative")
        Double protein,

        @NotNull(message = "Carbohydrates are required")
        @DecimalMin(value = "0.0", message = "Carbohydrates must not be negative")
        Double carbohydrates,

        @NotNull(message = "Fat is required")
        @DecimalMin(value = "0.0", message = "Fat must not be negative")
        Double fat,

        @Size(max = 255, message = "Source must not exceed 255 characters")
        String source,

        @DecimalMin(value = "0.0", message = "Fibre must not be negative")
        Double fibre) {
}

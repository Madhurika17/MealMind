package com.mealmind.backend.dto.profile;

import com.mealmind.backend.entity.ActivityLevel;
import com.mealmind.backend.entity.DietPreference;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotNull(message = "Age is required")
        @Min(value = 1, message = "Age must be at least 1")
        @Max(value = 120, message = "Age must not exceed 120")
        Integer age,

        @NotNull(message = "Height is required")
        @DecimalMin(value = "50.0", message = "Height must be at least 50 cm")
        @DecimalMax(value = "300.0", message = "Height must not exceed 300 cm")
        Double heightCm,

        @NotNull(message = "Weight is required")
        @DecimalMin(value = "10.0", message = "Weight must be at least 10 kg")
        @DecimalMax(value = "500.0", message = "Weight must not exceed 500 kg")
        Double weightKg,

        @NotNull(message = "Activity level is required")
        ActivityLevel activityLevel,

        @NotNull(message = "Diet preference is required")
        DietPreference dietPreference,

        @DecimalMin(value = "0.0", message = "Daily calorie target must not be negative")
        @DecimalMax(value = "10000.0", message = "Daily calorie target must not exceed 10000")
        Double dailyCalorieTarget) {
}

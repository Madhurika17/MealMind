package com.mealmind.backend.dto.profile;

import com.mealmind.backend.entity.ActivityLevel;
import com.mealmind.backend.entity.DietPreference;

public record ProfileResponse(
        String name,
        Integer age,
        Double heightCm,
        Double weightKg,
        ActivityLevel activityLevel,
        DietPreference dietPreference,
        Double dailyCalorieTarget) {
}

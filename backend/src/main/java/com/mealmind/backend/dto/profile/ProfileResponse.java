package com.mealmind.backend.dto.profile;

import com.mealmind.backend.entity.ActivityLevel;
import com.mealmind.backend.entity.DietPreference;
import com.mealmind.backend.entity.Gender;

public record ProfileResponse(
        String name,
        Integer age,
        Gender gender,
        Double heightCm,
        Double weightKg,
        ActivityLevel activityLevel,
        DietPreference dietPreference,
        Double dailyCalorieTarget) {
}

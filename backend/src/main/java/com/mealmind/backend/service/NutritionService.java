package com.mealmind.backend.service;

import com.mealmind.backend.dto.nutrition.DailyNutritionResponse;
import com.mealmind.backend.entity.Meal;
import com.mealmind.backend.repository.MealRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class NutritionService {

    private final MealRepository mealRepository;

    public NutritionService(MealRepository mealRepository) {
        this.mealRepository = mealRepository;
    }

    @Transactional
    public DailyNutritionResponse getDailyNutrition(Long userId, LocalDate date) {

        List<Meal> meals = mealRepository.findByUserIdAndMealDateOrderByCreatedAtDesc(userId, date);

        double totalCalories = 0.0;
        double protein = 0.0;
        double carbohydrates = 0.0;
        double fat = 0.0;
        double fibre = 0.0;

        for (Meal meal : meals) {

            totalCalories += meal.getTotalCalories() != null ? meal.getTotalCalories(): 0.0;

            for (var item : meal.getItems()) {

                protein += valueOrZero(item.getProtein());
                carbohydrates += valueOrZero(item.getCarbohydrates());
                fat += valueOrZero(item.getFat());
                fibre += valueOrZero(item.getFibre());
            }
        }

        return new DailyNutritionResponse(date, totalCalories, protein, carbohydrates, fat, fibre);
    }

    private double valueOrZero(Double value) {
        return value != null ? value : 0.0;
    }
}
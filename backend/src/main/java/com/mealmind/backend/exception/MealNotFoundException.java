package com.mealmind.backend.exception;

public class MealNotFoundException extends RuntimeException {

    public MealNotFoundException(Long mealId) {
        super("Meal not found: " + mealId);
    }
}
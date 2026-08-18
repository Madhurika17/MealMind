package com.mealmind.backend.exception;

public class FoodNotFoundException extends RuntimeException {

    public FoodNotFoundException(Long foodId) {
        super("Food not found: " + foodId);
    }
}

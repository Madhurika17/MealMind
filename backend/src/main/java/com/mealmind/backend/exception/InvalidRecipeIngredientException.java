package com.mealmind.backend.exception;

public class InvalidRecipeIngredientException extends RuntimeException {

    public InvalidRecipeIngredientException(String message) {
        super(message);
    }
}

package com.mealmind.backend.exception;

public class RecipeNotFoundException extends RuntimeException {

    public RecipeNotFoundException(Long recipeId) {
        super("Recipe not found: " + recipeId);
    }
}

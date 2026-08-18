package com.mealmind.backend.exception;

public class FoodInUseException extends RuntimeException {

    public FoodInUseException() {
        super("Food cannot be deleted because it is used by a recipe");
    }
}

package com.mealmind.backend.exception;

import com.mealmind.backend.entity.MealType;
import java.time.LocalDate;

public class DuplicateMealException extends RuntimeException {
    public DuplicateMealException(MealType mealType, LocalDate mealDate) {
        super("A " + mealType.name().toLowerCase() + " is already logged for " + mealDate
                + ". Add items to that meal instead.");
    }
}

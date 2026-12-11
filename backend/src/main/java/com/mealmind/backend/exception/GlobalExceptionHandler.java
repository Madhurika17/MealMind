package com.mealmind.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.List;
import java.util.Objects;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleUsernameAlreadyExists(UsernameAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ResponseEntity<ApiError> handleProfileNotFound(ProfileNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler({
            FoodNotFoundException.class,
            RecipeNotFoundException.class,
            MealNotFoundException.class,
            UserNotFoundException.class
    })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(DuplicateMealException.class)
    public ResponseEntity<ApiError> handleDuplicateMeal(DuplicateMealException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(FoodInUseException.class)
    public ResponseEntity<ApiError> handleFoodInUse(FoodInUseException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(InvalidRecipeIngredientException.class)
    public ResponseEntity<ApiError> handleInvalidRecipeIngredient(InvalidRecipeIngredientException exception) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        var messages = exception.getBindingResult().getAllErrors().stream()
                .map(GlobalExceptionHandler::describe)
                .toList();
        return ResponseEntity.badRequest().body(new ApiError(joinMessages(messages)));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(new ApiError("Malformed request body or invalid field value"));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException exception) {
        var messages = exception.getConstraintViolations().stream()
                .map(violation -> violation.getMessage())
                .toList();
        return ResponseEntity.badRequest().body(new ApiError(joinMessages(messages)));
    }

    /** Custom messages ("Name is required") are used as-is; default ones ("must not be null") get the field name. */
    private static String describe(ObjectError error) {
        var message = error.getDefaultMessage();
        if (error instanceof FieldError fieldError
                && (message == null || message.isEmpty() || Character.isLowerCase(message.charAt(0)))) {
            return fieldError.getField() + " " + (message == null || message.isEmpty() ? "is invalid" : message);
        }
        return message != null ? message : "Invalid request";
    }

    private static String joinMessages(List<String> messages) {
        var unique = messages.stream().filter(Objects::nonNull).distinct().sorted().toList();
        return unique.isEmpty() ? "Validation failed" : String.join(". ", unique) + ".";
    }
}

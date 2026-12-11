package com.mealmind.backend.controller;

import com.mealmind.backend.dto.meal.AddMealItemsRequest;
import com.mealmind.backend.dto.meal.MealRequest;
import com.mealmind.backend.dto.meal.MealResponse;
import com.mealmind.backend.service.MealService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/meals")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @PostMapping
    public ResponseEntity<MealResponse> createMeal(
            Authentication authentication,
            @Valid @RequestBody MealRequest request) {

        Long userId =
                Long.valueOf(authentication.getName());

        MealResponse response =
                mealService.createMeal(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<MealResponse>> getMeals(
            Authentication authentication) {

        Long userId =
                Long.valueOf(authentication.getName());

        return ResponseEntity.ok(
                mealService.getMeals(userId)
        );
    }

    @GetMapping("/{mealId}")
    public ResponseEntity<MealResponse> getMeal(
            Authentication authentication,
            @PathVariable Long mealId) {

        Long userId =
                Long.valueOf(authentication.getName());

        return ResponseEntity.ok(
                mealService.getMeal(userId, mealId)
        );
    }
    
    @PutMapping("/{mealId}")
    public ResponseEntity<MealResponse> updateMeal(Authentication authentication,@PathVariable Long mealId, @Valid @RequestBody MealRequest request) {

        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(
        mealService.updateMeal(userId, mealId, request));
}

    @PostMapping("/{mealId}/items")
    public ResponseEntity<MealResponse> addItems(
            Authentication authentication,
            @PathVariable Long mealId,
            @Valid @RequestBody AddMealItemsRequest request) {

        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(mealService.addItems(userId, mealId, request.items()));
    }

    @DeleteMapping("/{mealId}")
    public ResponseEntity<Void> deleteMeal(Authentication authentication,@PathVariable Long mealId) {

        Long userId = Long.valueOf(authentication.getName());
        mealService.deleteMeal(userId, mealId);
        return ResponseEntity.noContent().build();
    }
}
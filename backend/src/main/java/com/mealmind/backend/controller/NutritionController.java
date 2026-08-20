package com.mealmind.backend.controller;

import com.mealmind.backend.dto.nutrition.DailyNutritionResponse;
import com.mealmind.backend.service.NutritionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/nutrition")
public class NutritionController {

    private final NutritionService nutritionService;

    public NutritionController(NutritionService nutritionService) {
        this.nutritionService = nutritionService;
    }

    @GetMapping("/daily")
    public ResponseEntity<DailyNutritionResponse> getDailyNutrition(
            Authentication authentication, @RequestParam LocalDate date) {

        Long userId = Long.valueOf(authentication.getName());

        return ResponseEntity.ok(nutritionService.getDailyNutrition(userId, date));
    }
}
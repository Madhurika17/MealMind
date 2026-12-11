package com.mealmind.backend.repository;

import com.mealmind.backend.entity.Meal;
import com.mealmind.backend.entity.MealType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealRepository extends JpaRepository<Meal, Long> {

    List<Meal> findByUserIdOrderByMealDateDescCreatedAtDesc(Long userId);

    List<Meal> findByUserIdAndMealDateOrderByCreatedAtDesc(
            Long userId,
            LocalDate mealDate
    );

    Optional<Meal> findByIdAndUserId(Long id, Long userId);

    Optional<Meal> findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(
            Long userId,
            LocalDate mealDate,
            MealType mealType
    );
}
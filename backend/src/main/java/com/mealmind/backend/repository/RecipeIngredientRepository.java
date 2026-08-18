package com.mealmind.backend.repository;

import com.mealmind.backend.entity.RecipeIngredient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    List<RecipeIngredient> findByRecipeId(Long recipeId);

    boolean existsByFoodId(Long foodId);

    void deleteByRecipeId(Long recipeId);
}

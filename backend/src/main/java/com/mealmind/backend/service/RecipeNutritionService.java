package com.mealmind.backend.service;

import com.mealmind.backend.dto.recipe.RecipeNutritionResponse;
import com.mealmind.backend.entity.Recipe;
import com.mealmind.backend.entity.RecipeIngredient;
import com.mealmind.backend.exception.RecipeNotFoundException;
import com.mealmind.backend.repository.RecipeIngredientRepository;
import com.mealmind.backend.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class RecipeNutritionService {

    private final RecipeRepository recipeRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    public RecipeNutritionService(RecipeRepository recipeRepository, RecipeIngredientRepository recipeIngredientRepository) {
        this.recipeRepository = recipeRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    public RecipeNutritionResponse calculateForRecipe(Long recipeId) {

        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new RecipeNotFoundException(recipeId));
        List<RecipeIngredient> ingredients = recipeIngredientRepository.findByRecipeId(recipeId);

        return calculatePerServing(ingredients, recipe.getServings());
    }

    public RecipeNutritionResponse calculatePerServing(List<RecipeIngredient> ingredients,Double servings) {

        return new RecipeNutritionResponse( 
                calculateNutrient(ingredients, servings,ingredient -> ingredient.getFood().getCalories()),

                calculateNutrient(ingredients, servings, ingredient -> ingredient.getFood().getProtein()),

                calculateNutrient(ingredients, servings, ingredient -> ingredient.getFood().getCarbohydrates()),

                calculateNutrient(ingredients, servings, ingredient -> ingredient.getFood().getFat()),

                // Fibre is optional per food: ingredients without a value count as 0.
                calculateNutrient(ingredients, servings, ingredient -> ingredient.getFood().getFibre())
        );
    }

    private Double calculateNutrient(
            List<RecipeIngredient> ingredients,Double servings,
            Function<RecipeIngredient, Double> nutrientExtractor) {

        double total = ingredients.stream()
                .mapToDouble(ingredient -> {

                    Double nutrient = nutrientExtractor.apply(ingredient);
                    if (nutrient == null) {
                        return 0.0;
                    }

                    double quantityRatio = ingredient.getQuantity()/ ingredient.getFood().getServingQuantity();

                    return nutrient * quantityRatio;
                }).sum();
        return total / servings;
    }
}
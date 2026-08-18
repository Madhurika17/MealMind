package com.mealmind.backend.service;

import com.mealmind.backend.dto.recipe.RecipeIngredientRequest;
import com.mealmind.backend.dto.recipe.RecipeIngredientResponse;
import com.mealmind.backend.dto.recipe.RecipeRequest;
import com.mealmind.backend.dto.recipe.RecipeResponse;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.entity.Recipe;
import com.mealmind.backend.entity.RecipeIngredient;
import com.mealmind.backend.exception.FoodNotFoundException;
import com.mealmind.backend.exception.InvalidRecipeIngredientException;
import com.mealmind.backend.exception.RecipeNotFoundException;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.RecipeIngredientRepository;
import com.mealmind.backend.repository.RecipeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;
    private final FoodRepository foodRepository;
    private final RecipeNutritionService recipeNutritionService;

    public RecipeService(
            RecipeRepository recipeRepository,
            RecipeIngredientRepository recipeIngredientRepository,
            FoodRepository foodRepository,
            RecipeNutritionService recipeNutritionService) {
        this.recipeRepository = recipeRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
        this.foodRepository = foodRepository;
        this.recipeNutritionService = recipeNutritionService;
    }

    @Transactional(readOnly = true)
    public List<RecipeResponse> getRecipes() {
        return recipeRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecipeResponse getRecipe(Long recipeId) {
        return toResponse(findRecipe(recipeId));
    }

    @Transactional
    public RecipeResponse createRecipe(RecipeRequest request) {
        var recipe = recipeRepository.save(new Recipe(
                request.name(), request.description(), request.servings(), request.instructions(), request.source()));
        var ingredients = createIngredients(recipe, request.ingredients());
        return toResponse(recipe, ingredients);
    }

    @Transactional
    public RecipeResponse updateRecipe(Long recipeId, RecipeRequest request) {
        var recipe = findRecipe(recipeId);
        recipe.update(request.name(), request.description(), request.servings(), request.instructions(), request.source());
        recipeIngredientRepository.deleteByRecipeId(recipeId);
        var ingredients = createIngredients(recipe, request.ingredients());
        return toResponse(recipe, ingredients);
    }

    @Transactional
    public void deleteRecipe(Long recipeId) {
        var recipe = findRecipe(recipeId);
        recipeIngredientRepository.deleteByRecipeId(recipeId);
        recipeRepository.delete(recipe);
    }

    private List<RecipeIngredient> createIngredients(Recipe recipe, List<RecipeIngredientRequest> requests) {
        var ingredients = requests.stream()
                .map(request -> createIngredient(recipe, request))
                .toList();
        return recipeIngredientRepository.saveAll(ingredients);
    }

    private RecipeIngredient createIngredient(Recipe recipe, RecipeIngredientRequest request) {
        var food = foodRepository.findById(request.foodId())
                .orElseThrow(() -> new FoodNotFoundException(request.foodId()));
        validateIngredientUnit(food, request);
        return new RecipeIngredient(recipe, food, request.quantity(), request.unit());
    }

    private void validateIngredientUnit(Food food, RecipeIngredientRequest request) {
        if (!food.getServingUnit().equalsIgnoreCase(request.unit())) {
            throw new InvalidRecipeIngredientException(
                    "Ingredient unit must match the food serving unit: " + food.getServingUnit());
        }
    }

    private Recipe findRecipe(Long recipeId) {
        return recipeRepository.findById(recipeId).orElseThrow(() -> new RecipeNotFoundException(recipeId));
    }

    private RecipeResponse toResponse(Recipe recipe) {
        return toResponse(recipe, recipeIngredientRepository.findByRecipeId(recipe.getId()));
    }

    private RecipeResponse toResponse(Recipe recipe, List<RecipeIngredient> ingredients) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getDescription(),
                recipe.getServings(),
                recipe.getInstructions(),
                recipe.getSource(),
                ingredients.stream().map(this::toIngredientResponse).toList(),
                recipeNutritionService.calculatePerServing(ingredients, recipe.getServings()));
    }

    private RecipeIngredientResponse toIngredientResponse(RecipeIngredient ingredient) {
        return new RecipeIngredientResponse(
                ingredient.getId(),
                ingredient.getFood().getId(),
                ingredient.getFood().getName(),
                ingredient.getQuantity(),
                ingredient.getUnit());
    }
}

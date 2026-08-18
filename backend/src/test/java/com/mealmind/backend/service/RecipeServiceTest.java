package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import com.mealmind.backend.dto.recipe.RecipeIngredientRequest;
import com.mealmind.backend.dto.recipe.RecipeRequest;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.entity.Recipe;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.RecipeIngredientRepository;
import com.mealmind.backend.repository.RecipeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RecipeIngredientRepository recipeIngredientRepository;

    @Mock
    private FoodRepository foodRepository;

    private RecipeService recipeService;

    @BeforeEach
    void setUp() {
        recipeService = new RecipeService(
                recipeRepository, recipeIngredientRepository, foodRepository, new RecipeNutritionService(recipeRepository, recipeIngredientRepository));
    }

    @Test
    void createRecipeWithFoodIngredientsReturnsIngredientsAndNutrition() {
        var food = food(1L);
        var recipe = recipe(1L);
        when(recipeRepository.save(org.mockito.ArgumentMatchers.any(Recipe.class))).thenReturn(recipe);
        when(foodRepository.findById(1L)).thenReturn(Optional.of(food));
        when(recipeIngredientRepository.saveAll(org.mockito.ArgumentMatchers.anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = recipeService.createRecipe(recipeRequest());

        assertThat(response.ingredients()).hasSize(1);
        assertThat(response.ingredients().getFirst().foodName()).isEqualTo("Paneer");
        assertThat(response.nutritionPerServing().calories()).isEqualTo(100.00);
    }

    @Test
    void retrieveUpdateAndDeleteRecipe() {
        var food = food(1L);
        var recipe = recipe(1L);
        var ingredient = new com.mealmind.backend.entity.RecipeIngredient(recipe, food, 100.0, "g");
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));
        when(recipeIngredientRepository.findByRecipeId(1L)).thenReturn(List.of(ingredient));
        when(foodRepository.findById(1L)).thenReturn(Optional.of(food));
        when(recipeIngredientRepository.saveAll(org.mockito.ArgumentMatchers.anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(recipeService.getRecipe(1L).ingredients()).hasSize(1);
        assertThat(recipeService.updateRecipe(1L, recipeRequest()).name()).isEqualTo("Paneer Sabji");
        recipeService.deleteRecipe(1L);

        verify(recipeIngredientRepository, times(2)).deleteByRecipeId(1L);
        verify(recipeRepository).delete(recipe);
    }

    private RecipeRequest recipeRequest() {
        return new RecipeRequest(
        "Paneer Sabji", "Simple curry", 2.0, "Cook ingredients", "Test data",
        List.of(new RecipeIngredientRequest(1L, 100.0, "g")));
    }

    private Food food(Long id) {
        var food = new Food(
        "Paneer", "Dairy", "g", 100.0, 200.0,
        10.0, 20.0, 30.0, "Test data");
        ReflectionTestUtils.setField(food, "id", id);
        return food;
    }

    private Recipe recipe(Long id) {
        var recipe = new Recipe("Paneer Sabji", "Simple curry", 2.0, "Cook ingredients", "Test data");
        ReflectionTestUtils.setField(recipe, "id", id);
        return recipe;
    }
}

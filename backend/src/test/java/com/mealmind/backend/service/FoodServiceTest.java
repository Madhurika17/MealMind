package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mealmind.backend.dto.food.FoodRequest;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.RecipeIngredientRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FoodServiceTest {

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private RecipeIngredientRepository recipeIngredientRepository;

    @Captor
    private ArgumentCaptor<Food> foodCaptor;

    private FoodService foodService;

    @BeforeEach
    void setUp() {
        foodService = new FoodService(foodRepository, recipeIngredientRepository);
    }

    @Test
    void createFoodPersistsNutritionData() {
        var request = foodRequest("Paneer", "Dairy");
        when(foodRepository.save(org.mockito.ArgumentMatchers.any(Food.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = foodService.createFood(request);

        verify(foodRepository).save(foodCaptor.capture());
        assertThat(foodCaptor.getValue().getName()).isEqualTo("Paneer");
        assertThat(response.calories()).isEqualTo(265.00);
    }

    @Test
    void retrieveListAndSearchFoods() {
        var paneer = food("Paneer", 1L);
        when(foodRepository.findById(1L)).thenReturn(Optional.of(paneer));
        when(foodRepository.findAllByOrderByNameAsc()).thenReturn(List.of(paneer));
        when(foodRepository.findByNameContainingIgnoreCaseOrderByNameAsc("paneer")).thenReturn(List.of(paneer));

        assertThat(foodService.getFood(1L).name()).isEqualTo("Paneer");
        assertThat(foodService.getFoods()).hasSize(1);
        assertThat(foodService.searchFoods(" paneer ")).extracting(response -> response.name()).containsExactly("Paneer");
    }

    @Test
    void updateAndDeleteFood() {
        var paneer = food("Paneer", 1L);
        when(foodRepository.findById(1L)).thenReturn(Optional.of(paneer));
        when(recipeIngredientRepository.existsByFoodId(1L)).thenReturn(false);

        var updated = foodService.updateFood(1L, foodRequest("Low-fat Paneer", "Dairy"));
        foodService.deleteFood(1L);

        assertThat(updated.name()).isEqualTo("Low-fat Paneer");
        verify(foodRepository).delete(paneer);
    }

    private FoodRequest foodRequest(String name, String category) {
        return new FoodRequest(name, category, "g", 100.00, 265.00,
        18.30, 1.20, 20.80, "Test data", null);
    }

    private Food food(String name, Long id) {
        var food = new Food( name, "Dairy", "g", 100.00, 265.00,
        18.30, 1.20, 20.80, "Test data");
        ReflectionTestUtils.setField(food, "id", id);
        return food;
    }
}

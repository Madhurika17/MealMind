package com.mealmind.backend.service;

import com.mealmind.backend.dto.food.FoodRequest;
import com.mealmind.backend.dto.food.FoodResponse;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.exception.FoodInUseException;
import com.mealmind.backend.exception.FoodNotFoundException;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.RecipeIngredientRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    public FoodService(FoodRepository foodRepository, RecipeIngredientRepository recipeIngredientRepository) {
        this.foodRepository = foodRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Transactional(readOnly = true)
    public List<FoodResponse> getFoods() {
        return foodRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FoodResponse getFood(Long foodId) {
        return toResponse(findFood(foodId));
    }

    @Transactional(readOnly = true)
    public List<FoodResponse> searchFoods(String query) {
        return foodRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FoodResponse createFood(FoodRequest request) {
        var food = foodRepository.save(new Food(
                request.name(), request.category(), request.servingUnit(), request.servingQuantity(),
                request.calories(), request.protein(), request.carbohydrates(), request.fat(), request.source()));
        food.setFibre(request.fibre());
        return toResponse(food);
    }

    @Transactional
    public FoodResponse updateFood(Long foodId, FoodRequest request) {
        var food = findFood(foodId);
        food.update(
                request.name(), request.category(), request.servingUnit(), request.servingQuantity(),
                request.calories(), request.protein(), request.carbohydrates(), request.fat(), request.source());
        food.setFibre(request.fibre());
        return toResponse(food);
    }

    @Transactional
    public void deleteFood(Long foodId) {
        var food = findFood(foodId);
        if (recipeIngredientRepository.existsByFoodId(foodId)) {
            throw new FoodInUseException();
        }
        foodRepository.delete(food);
    }

    private Food findFood(Long foodId) {
        return foodRepository.findById(foodId).orElseThrow(() -> new FoodNotFoundException(foodId));
    }

    private FoodResponse toResponse(Food food) {
        return new FoodResponse(
                food.getId(), food.getName(), food.getCategory(), food.getServingUnit(), food.getServingQuantity(),
                food.getCalories(), food.getProtein(), food.getCarbohydrates(), food.getFat(), food.getSource(),
                food.getFibre());
    }
}

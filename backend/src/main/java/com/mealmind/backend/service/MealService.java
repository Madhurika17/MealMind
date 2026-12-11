package com.mealmind.backend.service;

import com.mealmind.backend.dto.meal.MealItemRequest;
import com.mealmind.backend.dto.meal.MealItemResponse;
import com.mealmind.backend.dto.meal.MealRequest;
import com.mealmind.backend.dto.meal.MealResponse;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.entity.Meal;
import com.mealmind.backend.entity.MealItem;
import com.mealmind.backend.entity.Recipe;
import com.mealmind.backend.entity.User;
import com.mealmind.backend.exception.DuplicateMealException;
import com.mealmind.backend.exception.FoodNotFoundException;
import com.mealmind.backend.exception.MealNotFoundException;
import com.mealmind.backend.exception.RecipeNotFoundException;
import com.mealmind.backend.exception.UserNotFoundException;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.MealRepository;
import com.mealmind.backend.repository.RecipeRepository;
import com.mealmind.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MealService {

    private final MealRepository mealRepository;
    private final FoodRepository foodRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;
    private final RecipeNutritionService recipeNutritionService;

    public MealService(
            MealRepository mealRepository,
            FoodRepository foodRepository,
            RecipeRepository recipeRepository,
            UserRepository userRepository,
            RecipeNutritionService recipeNutritionService) {

        this.mealRepository = mealRepository;
        this.foodRepository = foodRepository;
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
        this.recipeNutritionService = recipeNutritionService;
    }

    /**
     * Logs a meal. A user has at most one meal per type per day: if a meal of the same
     * type already exists for that date, the new items are appended to it instead of
     * creating a second BREAKFAST/LUNCH/DINNER/SNACK card.
     */
    @Transactional
    public MealResponse createMeal(
            Long userId,
            MealRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId));

        Meal meal = mealRepository
                .findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(
                        userId, request.mealDate(), request.mealType())
                .orElse(null);

        if (meal == null) {
            meal = new Meal();
            meal.setUser(user);
            meal.setMealType(request.mealType());
            meal.setMealDate(request.mealDate());
            meal.setInputType(request.inputType());
            meal.setRawInput(request.rawInput());
            meal.setCreatedAt(LocalDateTime.now());
        } else {
            meal.setRawInput(mergeRawInput(meal.getRawInput(), request.rawInput()));
        }

        for (MealItemRequest requestItem : request.items()) {
            meal.getItems().add(buildMealItem(meal, requestItem));
        }

        meal.setTotalCalories(sumCalories(meal));

        Meal savedMeal =
                mealRepository.save(meal);

        return toResponse(savedMeal);
    }

    /**
     * Appends items to one of the user's meals. Existing items keep their stored
     * nutrition snapshot; only the new items are calculated.
     */
    @Transactional
    public MealResponse addItems(Long userId, Long mealId, List<MealItemRequest> items) {
        Meal meal = mealRepository.findByIdAndUserId(mealId, userId)
                .orElseThrow(() -> new MealNotFoundException(mealId));

        for (MealItemRequest requestItem : items) {
            meal.getItems().add(buildMealItem(meal, requestItem));
        }

        meal.setTotalCalories(sumCalories(meal));
        return toResponse(mealRepository.save(meal));
    }

    /** Keeps every original input when items are added to an existing meal. */
    private String mergeRawInput(String existing, String added) {
        if (added == null || added.isBlank()) {
            return existing;
        }
        if (existing == null || existing.isBlank()) {
            return added;
        }
        return existing + "\n" + added;
    }

    /** Builds a meal item with a deterministic nutrition snapshot from the food or recipe. */
    private MealItem buildMealItem(Meal meal, MealItemRequest requestItem) {
        MealItem mealItem = new MealItem();
        mealItem.setMeal(meal);
        mealItem.setQuantity(requestItem.quantity());
        mealItem.setUnit(requestItem.unit());

        if (requestItem.foodId() != null) {
            Food food = foodRepository.findById(requestItem.foodId())
                    .orElseThrow(() -> new FoodNotFoundException(requestItem.foodId()));
            mealItem.setFood(food);

            double ratio = requestItem.quantity() / food.getServingQuantity();
            mealItem.setCalories(food.getCalories() * ratio);
            mealItem.setProtein(food.getProtein() * ratio);
            mealItem.setCarbohydrates(food.getCarbohydrates() * ratio);
            mealItem.setFat(food.getFat() * ratio);
            mealItem.setFibre(food.getFibre() != null ? food.getFibre() * ratio : null);
        } else {
            Recipe recipe = recipeRepository.findById(requestItem.recipeId())
                    .orElseThrow(() -> new RecipeNotFoundException(requestItem.recipeId()));
            mealItem.setRecipe(recipe);

            var nutrition = recipeNutritionService.calculateForRecipe(recipe.getId());
            double multiplier = requestItem.quantity();
            mealItem.setCalories(nutrition.calories() * multiplier);
            mealItem.setProtein(nutrition.protein() * multiplier);
            mealItem.setCarbohydrates(nutrition.carbohydrates() * multiplier);
            mealItem.setFat(nutrition.fat() * multiplier);
            mealItem.setFibre(nutrition.fibre() != null ? nutrition.fibre() * multiplier : null);
        }

        return mealItem;
    }

    private double sumCalories(Meal meal) {
        return meal.getItems().stream()
                .mapToDouble(item -> item.getCalories() != null ? item.getCalories() : 0.0)
                .sum();
    }

    @Transactional
    public MealResponse getMeal(
            Long userId,
            Long mealId) {

        Meal meal = mealRepository
                .findByIdAndUserId(mealId, userId)
                .orElseThrow(() ->
                        new MealNotFoundException(mealId));

        return toResponse(meal);
    }

    @Transactional
    public List<MealResponse> getMeals(Long userId) {

        return mealRepository
                .findByUserIdOrderByMealDateDescCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MealResponse toResponse(Meal meal) {

        List<MealItemResponse> items =
                meal.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList();

        return new MealResponse(
                meal.getId(),
                meal.getMealType(),
                meal.getMealDate(),
                meal.getInputType(),
                meal.getRawInput(),
                meal.getTotalCalories(),
                meal.getCreatedAt(),
                items
        );
    }

    private MealItemResponse toItemResponse(
            MealItem item) {

        return new MealItemResponse(
                item.getId(),

                item.getFood() != null
                        ? item.getFood().getId()
                        : null,

                item.getFood() != null
                        ? item.getFood().getName()
                        : null,

                item.getRecipe() != null
                        ? item.getRecipe().getId()
                        : null,

                item.getRecipe() != null
                        ? item.getRecipe().getName()
                        : null,

                item.getDescription(),
                item.getQuantity(),
                item.getUnit(),
                item.getEstimatedGrams(),
                item.getCalories(),
                item.getProtein(),
                item.getCarbohydrates(),
                item.getFat(),
                item.getFibre(),
                item.getConfidenceScore()
        );
    }

    @Transactional
    public MealResponse updateMeal(Long userId, Long mealId, MealRequest request) {

        Meal meal = mealRepository.findByIdAndUserId(mealId, userId)
            .orElseThrow(() -> new MealNotFoundException(mealId));

        // Moving this meal onto a date/type that already has a meal would create a duplicate card.
        mealRepository
                .findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(
                        userId, request.mealDate(), request.mealType())
                .filter(other -> !other.getId().equals(mealId))
                .ifPresent(other -> {
                    throw new DuplicateMealException(request.mealType(), request.mealDate());
                });

        meal.setMealType(request.mealType());
        meal.setMealDate(request.mealDate());
        meal.setInputType(request.inputType());
        meal.setRawInput(request.rawInput());

        // Remove the old items. Orphan removal deletes them from the database.
        meal.getItems().clear();
        for (MealItemRequest requestItem : request.items()) {
            meal.getItems().add(buildMealItem(meal, requestItem));
        }

        meal.setTotalCalories(sumCalories(meal));
        return toResponse(mealRepository.save(meal));
    }

    @Transactional
        public void deleteMeal(Long userId, Long mealId) {
        Meal meal = mealRepository.findByIdAndUserId(mealId, userId).orElseThrow(() -> new MealNotFoundException(mealId));
        mealRepository.delete(meal);
    }
}
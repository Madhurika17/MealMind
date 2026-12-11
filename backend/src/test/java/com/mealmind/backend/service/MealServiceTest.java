package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mealmind.backend.dto.meal.MealItemRequest;
import com.mealmind.backend.dto.meal.MealRequest;
import com.mealmind.backend.entity.Food;
import com.mealmind.backend.entity.InputType;
import com.mealmind.backend.entity.Meal;
import com.mealmind.backend.entity.MealItem;
import com.mealmind.backend.entity.MealType;
import com.mealmind.backend.entity.User;
import com.mealmind.backend.exception.DuplicateMealException;
import com.mealmind.backend.repository.FoodRepository;
import com.mealmind.backend.repository.MealRepository;
import com.mealmind.backend.repository.RecipeRepository;
import com.mealmind.backend.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class MealServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 10);

    @Mock
    private MealRepository mealRepository;
    @Mock
    private FoodRepository foodRepository;
    @Mock
    private RecipeRepository recipeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RecipeNutritionService recipeNutritionService;

    private MealService mealService;
    private User user;
    private Food idli;

    @BeforeEach
    void setUp() {
        mealService = new MealService(
                mealRepository, foodRepository, recipeRepository, userRepository, recipeNutritionService);
        user = new User("user-a", "password-hash");
        idli = new Food("Idli", "Breakfast", "piece", 1.0, 58.0, 2.0, 12.0, 0.2, "test");
        ReflectionTestUtils.setField(idli, "id", 9L);
    }

    private void stubCreateDependencies() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(foodRepository.findById(9L)).thenReturn(Optional.of(idli));
        when(mealRepository.save(any(Meal.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createMealCreatesNewMealWhenNoneExistsForTypeAndDate() {
        stubCreateDependencies();
        when(mealRepository.findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(1L, DATE, MealType.DINNER))
                .thenReturn(Optional.empty());

        var response = mealService.createMeal(1L, request(2.0));

        assertThat(response.mealType()).isEqualTo(MealType.DINNER);
        assertThat(response.items()).hasSize(1);
        assertThat(response.totalCalories()).isEqualTo(116.0);
    }

    @Test
    void createMealAppendsItemsToExistingMealOfSameTypeAndDate() {
        stubCreateDependencies();
        var existing = existingDinner();
        when(mealRepository.findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(1L, DATE, MealType.DINNER))
                .thenReturn(Optional.of(existing));

        var response = mealService.createMeal(1L, request(3.0));

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.items()).hasSize(2);
        assertThat(response.totalCalories()).isEqualTo(100.0 + 174.0);
    }

    @Test
    void addItemsAppendsWithoutChangingExistingItemSnapshots() {
        var existing = existingDinner();
        when(mealRepository.findByIdAndUserId(42L, 1L)).thenReturn(Optional.of(existing));
        when(foodRepository.findById(9L)).thenReturn(Optional.of(idli));
        when(mealRepository.save(any(Meal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = mealService.addItems(1L, 42L, List.of(new MealItemRequest(9L, null, 1.0, "piece")));

        assertThat(response.items()).hasSize(2);
        assertThat(response.items().get(0).calories()).isEqualTo(100.0);
        assertThat(response.totalCalories()).isEqualTo(158.0);
    }

    @Test
    void updateMealRejectsMovingOntoAnotherMealsTypeAndDate() {
        var mealBeingEdited = existingDinner();
        ReflectionTestUtils.setField(mealBeingEdited, "id", 7L);
        when(mealRepository.findByIdAndUserId(7L, 1L)).thenReturn(Optional.of(mealBeingEdited));
        when(mealRepository.findFirstByUserIdAndMealDateAndMealTypeOrderByCreatedAtAsc(1L, DATE, MealType.DINNER))
                .thenReturn(Optional.of(existingDinner()));

        assertThatThrownBy(() -> mealService.updateMeal(1L, 7L, request(1.0)))
                .isInstanceOf(DuplicateMealException.class);
        verify(mealRepository, never()).save(any(Meal.class));
    }

    private MealRequest request(double quantity) {
        return new MealRequest(
                MealType.DINNER, DATE, InputType.MANUAL, null,
                List.of(new MealItemRequest(9L, null, quantity, "piece")));
    }

    private Meal existingDinner() {
        var meal = new Meal();
        ReflectionTestUtils.setField(meal, "id", 42L);
        meal.setUser(user);
        meal.setMealType(MealType.DINNER);
        meal.setMealDate(DATE);
        meal.setInputType(InputType.MANUAL);
        meal.setCreatedAt(LocalDateTime.of(2026, 12, 10, 20, 0));

        var item = new MealItem();
        item.setMeal(meal);
        item.setQuantity(1.0);
        item.setCalories(100.0);
        meal.getItems().add(item);
        meal.setTotalCalories(100.0);
        return meal;
    }
}

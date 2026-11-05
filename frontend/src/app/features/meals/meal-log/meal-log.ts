import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MealService, MealResponse, MealRequest, MealItemRequest, FoodResponse } from '../meal.service';

@Component({
  selector: 'app-meal-log',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './meal-log.html',
  styleUrl: './meal-log.css'
})
export class MealLogComponent implements OnInit {
  private mealService = inject(MealService);
  private destroyRef = inject(DestroyRef);

  // Data Collections
  meals: MealResponse[] = [];
  foodResults: FoodResponse[] = [];
  selectedFood: FoodResponse | null = null;

  // Form Fields
  mealType: string = 'BREAKFAST';
  foodName: string = '';
  quantity: number | null = null;
  unit: string = 'pieces';

  // Status & UI States
  isLoading: boolean = false;
  isSaving: boolean = false;
  errorMessage: string = '';
  successMessage: string = '';
  validationError: string = '';

  ngOnInit(): void {
    this.loadMeals();
  }

  loadMeals(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.mealService.getMeals()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (mealsData: MealResponse[]) => {
          this.meals = mealsData || [];
          this.isLoading = false;
        },
        error: (error) => {
          console.error('Failed to load meals:', error);
          this.errorMessage = 'Unable to load your meals. Please try again.';
          this.isLoading = false;
        }
      });
  }

  searchFoods(): void {
    if (!this.foodName || this.foodName.trim().length < 2) {
      this.foodResults = [];
      return;
    }

    this.mealService.searchFoods(this.foodName.trim())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (results: FoodResponse[]) => {
          this.foodResults = results || [];
        },
        error: (error) => {
          console.error('Food search error:', error);
          this.foodResults = [];
        }
      });
  }

  selectFood(food: FoodResponse): void {
    this.selectedFood = food;
    this.foodName = food.name;
    if (food.servingUnit) {
      this.unit = food.servingUnit;
    }
    this.foodResults = [];
  }

  addFood(): void {
    this.validationError = '';
    this.successMessage = '';
    this.errorMessage = '';

    const trimmedName = this.foodName ? this.foodName.trim() : '';

    if (!trimmedName) {
      this.validationError = 'Please select or enter a food name.';
      return;
    }

    if (!this.quantity || this.quantity <= 0) {
      this.validationError = 'Please enter a valid quantity greater than 0.';
      return;
    }

    const itemPayload: MealItemRequest = {
      foodName: trimmedName,
      quantity: this.quantity,
      unit: this.unit
    };

    if (this.selectedFood && this.selectedFood.name.toLowerCase() === trimmedName.toLowerCase()) {
      itemPayload.foodId = this.selectedFood.id;
      if (this.selectedFood.calories != null) {
        itemPayload.calories = this.selectedFood.calories * this.quantity;
      }
      if (this.selectedFood.protein != null) {
        itemPayload.protein = this.selectedFood.protein * this.quantity;
      }
      if (this.selectedFood.carbohydrates != null) {
        itemPayload.carbohydrates = this.selectedFood.carbohydrates * this.quantity;
      }
      if (this.selectedFood.fat != null) {
        itemPayload.fat = this.selectedFood.fat * this.quantity;
      }
    }

    const mealRequest: MealRequest = {
      mealType: this.mealType,
      items: [itemPayload]
    };

    this.isSaving = true;

    this.mealService.createMeal(mealRequest)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (createdMeal: MealResponse) => {
          this.isSaving = false;
          this.handleMealCreated(createdMeal);
          this.resetForm();
          this.successMessage = 'Food logged successfully!';
          setTimeout(() => this.successMessage = '', 4000);
        },
        error: (error) => {
          console.error('Failed to create meal:', error);
          this.isSaving = false;
          this.errorMessage = 'Failed to log food item. Please try again.';
        }
      });
  }

  handleMealCreated(newMeal: MealResponse): void {
    const existingIndex = this.meals.findIndex(m => m.id === newMeal.id);
    if (existingIndex !== -1) {
      this.meals[existingIndex] = newMeal;
    } else {
      this.meals.unshift(newMeal);
    }
  }

  resetForm(): void {
    this.foodName = '';
    this.quantity = null;
    this.unit = 'pieces';
    this.selectedFood = null;
    this.foodResults = [];
    this.validationError = '';
  }

  getMealTypeLabel(type: string): string {
    switch (type?.toUpperCase()) {
      case 'BREAKFAST': return '🍳 Breakfast';
      case 'LUNCH': return '🥗 Lunch';
      case 'DINNER': return '🍽️ Dinner';
      case 'SNACK': return '🍎 Snack';
      default: return type || 'Meal';
    }
  }
}
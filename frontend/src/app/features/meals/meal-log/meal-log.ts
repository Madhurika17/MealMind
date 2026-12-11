import { Component, OnInit, inject, DestroyRef, ChangeDetectorRef } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { GroupedMeal, MAX_QUANTITY, findPrimaryMeal, groupMealsByDateAndType } from '../meal-grouping';
import {MealService, MealResponse, MealRequest, MealItemRequest, FoodResponse} from '../meal.service';

interface DraftMealItem {
  food: FoodResponse;
  quantity: number;
  unit: string;
}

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
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  meals: MealResponse[] = [];
  foodResults: FoodResponse[] = [];
  selectedFood: FoodResponse | null = null;
  draftItems: DraftMealItem[] = [];
  mealType = 'BREAKFAST';
  readonly today = this.getTodayDate();
  mealDate = this.today;
  foodName = '';
  quantity: number | null = null;
  unit = '';
  isLoading = false;
  isSearching = false;
  isSaving = false;
  errorMessage = '';
  successMessage = '';
  validationError = '';

  ngOnInit(): void {
    this.loadMeals();
  }

  private getTodayDate(): string {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  /** One card per meal type for the selected day, with items and totals combined. */
  get selectedDateMeals(): GroupedMeal[] {
    return groupMealsByDateAndType(this.meals.filter(meal => meal.mealDate === this.historyDate));
  }

  get draftTotalCalories(): number {
    return this.draftItems.reduce((total, item) => total + this.getItemCalories(item),0);
  }

  get draftTotalProtein(): number {
    return this.draftItems.reduce((total, item) => total + this.getItemMacro(item, 'protein'),0);
  }

  get draftTotalCarbs(): number {
    return this.draftItems.reduce((total, item) => total + this.getItemMacro(item, 'carbohydrates'),0);
  }

  get draftTotalFat(): number {
    return this.draftItems.reduce((total, item) => total + this.getItemMacro(item, 'fat'),0);
  }

  private getItemRatio(item: DraftMealItem): number {
    return item.quantity / item.food.servingQuantity;
  }

  getItemCalories(item: DraftMealItem): number {
    return item.food.calories * this.getItemRatio(item);
  }

  getItemMacro(
    item: DraftMealItem, macro: 'protein' | 'carbohydrates' | 'fat'
  ): number {
    return item.food[macro] * this.getItemRatio(item);
  }

  loadMeals(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.mealService.getMeals()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (meals) => {
          this.meals = meals || [];
          this.isLoading = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load meals:', error);
          this.errorMessage = 'Unable to load your meals. Please try again.';
          this.isLoading = false;
          this.cdr.markForCheck();
        }
      });
  }
  historyDate = this.getTodayDate();

  onFoodNameChange(): void {
    this.selectedFood = null;
    this.unit = '';
    this.quantity = null;
    this.searchFoods();
  }

  searchFoods(): void {
    const query = this.foodName.trim();

    if (query.length < 2) {
      this.foodResults = [];
      this.isSearching = false;
      return;
    }

    this.isSearching = true;
    this.mealService.searchFoods(query)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (results) => {
          this.foodResults = results || [];
          this.isSearching = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Food search error:', error);
          this.foodResults = [];
          this.isSearching = false;
          this.cdr.markForCheck();
        }
      });
  }

  selectFood(food: FoodResponse): void {
    this.selectedFood = food;
    this.foodName = food.name;
    this.quantity = food.servingQuantity;
    this.unit = food.servingUnit;
    this.foodResults = [];
    this.validationError = '';
  }

  addFood(): void {
    this.validationError = '';
    this.successMessage = '';
    this.errorMessage = '';
    if (!this.selectedFood) {
      this.validationError = 'Please select a food from the search results.';
      return;
    }
    if (
      this.quantity === null ||
      !Number.isFinite(this.quantity) ||
      this.quantity <= 0
    ) {
      this.validationError = 'Please enter a valid quantity greater than 0.';
      return;
    }
    if (this.quantity > MAX_QUANTITY) {
      this.validationError = `Quantity must not exceed ${MAX_QUANTITY}.`;
      return;
    }

    const draftItem: DraftMealItem = {
      food: this.selectedFood,
      quantity: this.quantity,
      unit: this.selectedFood.servingUnit
    };

    this.draftItems.push(draftItem);
    this.foodName = '';
    this.quantity = null;
    this.unit = '';
    this.selectedFood = null;
    this.foodResults = [];
  }

  removeDraftItem(index: number): void {
    this.draftItems.splice(index, 1);
  }

  saveMeal(): void {
    this.validationError = '';
    this.errorMessage = '';
    this.successMessage = '';

    if (this.draftItems.length === 0) {
      this.validationError = 'Please add at least one food item.';
      return;
    }

    const items: MealItemRequest[] = this.draftItems.map(item => ({
      foodId: item.food.id,
      quantity: item.quantity,
      unit: item.unit
    }));

    // If this day already has a meal of this type, add the items to it instead of creating another.
    const existingMeal = findPrimaryMeal(this.meals, this.mealDate, this.mealType);

    const save$: Observable<MealResponse> = existingMeal
      ? this.mealService.addItemsToMeal(existingMeal.id, items)
      : this.mealService.createMeal({
          mealType: this.mealType,
          mealDate: this.mealDate,
          inputType: 'MANUAL',
          items
        } satisfies MealRequest);

    this.isSaving = true;

    save$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (savedMeal) => {
          this.meals = [savedMeal, ...this.meals.filter(meal => meal.id !== savedMeal.id)];
          this.draftItems = [];
          this.resetForm();
          // Show the saved meal in "Logged Meals" even if it was logged for another date.
          this.historyDate = savedMeal.mealDate;
          this.isSaving = false;
          this.successMessage = existingMeal
            ? `Added to your ${this.getMealTypeLabel(savedMeal.mealType).replace(/^\S+\s/, '').toLowerCase()}.`
            : 'Your meal has been saved successfully!';
          this.cdr.markForCheck();
        },
        error: (error: HttpErrorResponse) => {
          console.error('Failed to save meal:', error);
          this.isSaving = false;
          this.errorMessage = error.error?.message || 'Failed to save your meal. Please try again.';
          this.cdr.markForCheck();
        }
      });
  }

  resetForm(): void {
    this.foodName = '';
    this.quantity = null;
    this.unit = '';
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
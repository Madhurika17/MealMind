import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {MealService, MealResponse, MealItemResponse, MealRequest} from '../meal.service';

@Component({
  selector: 'app-meal-history',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './meal-history.html',
  styleUrl: './meal-history.css'
})
export class MealHistory implements OnInit {

  private readonly mealService = inject(MealService);
  private readonly destroyRef = inject(DestroyRef);

  meals: MealResponse[] = [];
  isLoading = false;
  errorMessage = '';
  selectedMeal: MealResponse | null = null;
  isLoadingDetails = false;
  selectedDate = '';
  selectedMealType = 'ALL';
  editingMealId: number | null = null;
  editingMealType = '';
  editingMealDate = '';
  editingItems: MealItemResponse[] = [];
  isSavingEdit = false;
  isDeletingMealId: number | null = null;
  editErrorMessage = '';

  ngOnInit(): void {
    this.loadMeals();
  }

  get filteredMeals(): MealResponse[] {
    return this.meals.filter(meal => {
      const matchesDate =
        !this.selectedDate || meal.mealDate === this.selectedDate;
      const matchesType =
        this.selectedMealType === 'ALL' ||
        meal.mealType === this.selectedMealType;
      return matchesDate && matchesType;
    });
  }

  get totalCalories(): number {
    return this.filteredMeals.reduce((total, meal) => total + Number(meal.totalCalories || 0),0);
  }

  get totalProtein(): number {
    return this.getMacroTotal('protein');
  }

  get totalCarbs(): number {
    return this.getMacroTotal('carbohydrates');
  }

  get totalFat(): number {
    return this.getMacroTotal('fat');
  }

  get selectedMealProtein(): number {
    return this.selectedMeal?.items.reduce((total, item) => total + Number(item.protein || 0),0) ?? 0;
  }

  get selectedMealCarbs(): number {
    return this.selectedMeal?.items.reduce((total, item) => total + Number(item.carbohydrates || 0),0) ?? 0;
  }

  get selectedMealFat(): number {
    return this.selectedMeal?.items.reduce((total, item) => total + Number(item.fat || 0),0) ?? 0;
  }


  private getMacroTotal(
    macro: 'protein' | 'carbohydrates' | 'fat'
  ): number {
    return this.filteredMeals.reduce((total, meal) => {
      const mealTotal = meal.items.reduce((sum, item) => sum + Number(item[macro] || 0),0);
      return total + mealTotal;
    }, 0);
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
        },
        error: (error) => {
          console.error('Failed to load meal history:', error);
          this.errorMessage = 'Failed to load meal history.';
          this.isLoading = false;
        }
      });
  }

  viewMeal(mealId: number): void {
    this.isLoadingDetails = true;
    this.selectedMeal = null;

    this.mealService.getMeal(mealId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (meal) => {
          this.selectedMeal = meal;
          this.isLoadingDetails = false;
        },
        error: (error) => {
          console.error('Failed to load meal details:', error);
          this.errorMessage = 'Unable to load meal details.';
          this.isLoadingDetails = false;
        }
      });
  }

  closeDetails(): void {
    this.selectedMeal = null;
  }

  clearFilters(): void {
    this.selectedDate = '';
    this.selectedMealType = 'ALL';
    this.selectedMeal = null;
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
  
  startEditing(meal: MealResponse): void {
    this.editingMealId = meal.id;
    this.editingMealType = meal.mealType;
    this.editingMealDate = meal.mealDate;
    this.editingItems = meal.items.map(item => ({ ...item }));
    this.editErrorMessage = '';
  }

  cancelEditing(): void {
    this.editingMealId = null;
    this.editingItems = [];
    this.editErrorMessage = '';
  }

  removeEditingItem(index: number): void {
    this.editingItems.splice(index, 1);
  }

  saveMealChanges(meal: MealResponse): void {
    this.editErrorMessage = '';

    if (!this.editingItems.length) {
      this.editErrorMessage = 'A meal must contain at least one item.';
      return;
    }

    if (this.editingItems.some(item =>
      !Number.isFinite(Number(item.quantity)) || Number(item.quantity) <= 0
    )) {
      this.editErrorMessage = 'Every item must have a quantity greater than zero.';
      return;
    }

    if (this.editingItems.some(item => !item.foodId && !item.recipeId)) {
      this.editErrorMessage =
        'One or more items cannot be edited because their food or recipe ID is missing.';
      return;
    }

    const request: MealRequest = {
      mealType: this.editingMealType,
      mealDate: this.editingMealDate,
      inputType: meal.inputType,
      rawInput: meal.rawInput,
      items: this.editingItems.map(item => ({
        foodId: item.foodId,
        recipeId: item.recipeId,
        quantity: Number(item.quantity),
        unit: item.unit
      }))
    };

    this.isSavingEdit = true;

    this.mealService.updateMeal(meal.id, request).subscribe({
      next: (updatedMeal) => {
        this.meals = this.meals.map(existing =>
          existing.id === updatedMeal.id ? updatedMeal : existing
        );

        this.selectedMeal = updatedMeal;
        this.editingMealId = null;
        this.editingItems = [];
        this.isSavingEdit = false;
      },
      error: (error) => {
        console.error('Failed to update meal:', error);
        this.editErrorMessage = 'Could not update this meal. Please try again.';
        this.isSavingEdit = false;
      }
    });
  }

  deleteMeal(mealId: number): void {
    if (!window.confirm('Are you sure you want to delete this meal?')) {
      return;
    }

    this.isDeletingMealId = mealId;

    this.mealService.deleteMeal(mealId).subscribe({
      next: () => {
        this.meals = this.meals.filter(meal => meal.id !== mealId);

        if (this.selectedMeal?.id === mealId) {
          this.selectedMeal = null;
        }

        if (this.editingMealId === mealId) {
          this.cancelEditing();
        }

        this.isDeletingMealId = null;
      },
      error: (error) => {
        console.error('Failed to delete meal:', error);
        this.errorMessage = 'Could not delete this meal. Please try again.';
        this.isDeletingMealId = null;
      }
    });
  }
}
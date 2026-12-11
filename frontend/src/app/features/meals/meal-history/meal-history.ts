import { Component, OnInit, inject, DestroyRef, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, forkJoin, of, switchMap } from 'rxjs';
import { GroupedMeal, MAX_QUANTITY, groupMealsByDateAndType } from '../meal-grouping';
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
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  meals: MealResponse[] = [];
  isLoading = false;
  errorMessage = '';
  selectedMeal: MealResponse | null = null;
  isLoadingDetails = false;
  readonly today = this.getLocalDate();
  selectedDate = this.today;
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

  /** One card per meal type per day; duplicates in storage are combined. */
  get filteredMeals(): GroupedMeal[] {
    return groupMealsByDateAndType(this.meals.filter(meal => {
      const matchesDate =
        !this.selectedDate || meal.mealDate === this.selectedDate;
      const matchesType =
        this.selectedMealType === 'ALL' ||
        meal.mealType === this.selectedMealType;
      return matchesDate && matchesType;
    }));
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
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load meal history:', error);
          this.errorMessage = 'Failed to load meal history.';
          this.isLoading = false;
          this.cdr.markForCheck();
        }
      });
  }

  viewMeal(mealId: number): void {
    const group = this.findGroup(mealId);
    if (group && group.memberIds.length > 1) {
      this.selectedMeal = group;
      return;
    }

    this.isLoadingDetails = true;
    this.selectedMeal = null;

    this.mealService.getMeal(mealId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (meal) => {
          this.selectedMeal = meal;
          this.isLoadingDetails = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load meal details:', error);
          this.errorMessage = 'Unable to load meal details.';
          this.isLoadingDetails = false;
          this.cdr.markForCheck();
        }
      });
  }

  /** Moves the date filter one day back (-1) or forward (+1), never past today. */
  shiftDate(days: number): void {
    const base = this.selectedDate || this.today;
    const [year, month, day] = base.split('-').map(Number);
    const value = this.formatDate(new Date(year, month - 1, day + days));
    this.selectedDate = value > this.today ? this.today : value;
    this.selectedMeal = null;
  }

  private findGroup(mealId: number): GroupedMeal | undefined {
    return groupMealsByDateAndType(this.meals).find(group => group.id === mealId);
  }

  private getLocalDate(): string {
    return this.formatDate(new Date());
  }

  private formatDate(date: Date): string {
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }

  closeDetails(): void {
    this.selectedMeal = null;
  }

  clearFilters(): void {
    this.selectedDate = this.today;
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

    if (this.editingItems.some(item => Number(item.quantity) > MAX_QUANTITY)) {
      this.editErrorMessage = `Quantities must not exceed ${MAX_QUANTITY}.`;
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

    // A combined card may represent several stored meals: keep the primary, delete the rest.
    const duplicateIds = (this.findGroup(meal.id)?.memberIds ?? [meal.id]).filter(id => id !== meal.id);
    const deleteDuplicates$: Observable<unknown> = duplicateIds.length
      ? forkJoin(duplicateIds.map(id => this.mealService.deleteMeal(id)))
      : of(null);

    deleteDuplicates$.pipe(
      switchMap(() => this.mealService.updateMeal(meal.id, request))
    ).subscribe({
      next: (updatedMeal) => {
        this.meals = this.meals
          .filter(existing => !duplicateIds.includes(existing.id))
          .map(existing => existing.id === updatedMeal.id ? updatedMeal : existing);

        this.selectedMeal = updatedMeal;
        this.editingMealId = null;
        this.editingItems = [];
        this.isSavingEdit = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Failed to update meal:', error);
        this.editErrorMessage = error.error?.message || 'Could not update this meal. Please try again.';
        this.isSavingEdit = false;
        this.cdr.markForCheck();
      }
    });
  }

  deleteMeal(mealId: number): void {
    if (!window.confirm('Are you sure you want to delete this meal?')) {
      return;
    }

    this.isDeletingMealId = mealId;
    const memberIds = this.findGroup(mealId)?.memberIds ?? [mealId];

    forkJoin(memberIds.map(id => this.mealService.deleteMeal(id))).subscribe({
      next: () => {
        this.meals = this.meals.filter(meal => !memberIds.includes(meal.id));

        if (this.selectedMeal?.id === mealId) {
          this.selectedMeal = null;
        }

        if (this.editingMealId === mealId) {
          this.cancelEditing();
        }

        this.isDeletingMealId = null;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Failed to delete meal:', error);
        this.errorMessage = 'Could not delete this meal. Please try again.';
        this.isDeletingMealId = null;
        this.cdr.markForCheck();
      }
    });
  }
}
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  MealService,
  MealResponse
} from '../meal.service';

@Component({
  selector: 'app-meal-history',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './meal-history.html',
  styleUrl: './meal-history.css'
})
export class MealHistory implements OnInit {

  private readonly mealService = inject(MealService);

  meals: MealResponse[] = [];
  isLoading = false;
  errorMessage = '';
  selectedMeal: MealResponse | null = null;
  isLoadingDetails = false;

  ngOnInit(): void {
    this.loadMeals();
  }

  loadMeals(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.mealService.getMeals().subscribe({
      next: (meals) => {
        this.meals = meals;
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

    this.mealService.getMeal(mealId).subscribe({
        next: (meal) => {
        this.selectedMeal = meal;
        this.isLoadingDetails = false;
        },
        error: (error) => {
        console.error('Failed to load meal details:', error);
        this.isLoadingDetails = false;
        }
    });
  }
}
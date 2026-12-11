import { Component, OnInit, inject, DestroyRef, ChangeDetectorRef } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ProfileService, UserProfile } from '../../core/services/profile.service';
import { MealService, MealResponse, DailyNutritionResponse } from '../meals/meal.service';
import { groupMealsByDateAndType } from '../meals/meal-grouping';

interface MealGroup {
  type: string;
  label: string;
  meals: MealResponse[];
  totalCalories: number;
}

const MEAL_TYPES: { type: string; label: string }[] = [
  { type: 'BREAKFAST', label: 'Breakfast' },
  { type: 'LUNCH', label: 'Lunch' },
  { type: 'DINNER', label: 'Dinner' },
  { type: 'SNACK', label: 'Snacks' }
];

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {

  private profileService = inject(ProfileService);
  private mealService = inject(MealService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);

  profile: UserProfile | null = null;
  todayMeals: MealResponse[] = [];
  nutrition: DailyNutritionResponse | null = null;

  todayDate = this.getLocalDate();
  todayLabel = new Intl.DateTimeFormat('en-IN', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric'
  }).format(new Date());
  greeting = this.getGreeting();

  profileLoading = true;
  mealsLoading = true;
  nutritionLoading = true;

  /** True when the user has no profile yet (backend returns 404). */
  profileMissing = false;
  profileError = '';
  mealsError = '';
  nutritionError = '';

  ngOnInit(): void {
    this.loadProfile();
    this.loadTodayMeals();
    this.loadTodayNutrition();
  }

  private loadProfile(): void {
    this.profileService.getProfile()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.profile = profile;
          this.profileLoading = false;
          this.cdr.markForCheck();
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 404) {
            this.profileMissing = true;
          } else {
            console.error('Failed to load profile:', error);
            this.profileError = 'Unable to load your profile right now.';
          }
          this.profileLoading = false;
          this.cdr.markForCheck();
        }
      });
  }

  private loadTodayMeals(): void {
    // The backend has no date filter on GET /meals yet, so filter to today on the client.
    this.mealService.getMeals()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (meals) => {
          this.todayMeals = (meals ?? []).filter(meal => meal.mealDate === this.todayDate);
          this.mealsLoading = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load meals:', error);
          this.mealsError = 'Unable to load today’s meals.';
          this.mealsLoading = false;
          this.cdr.markForCheck();
        }
      });
  }

  private loadTodayNutrition(): void {
    this.mealService.getDailyNutrition(this.todayDate)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (nutrition) => {
          this.nutrition = nutrition;
          this.nutritionLoading = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load today’s nutrition:', error);
          this.nutritionError = 'Unable to load today’s nutrition summary.';
          this.nutritionLoading = false;
          this.cdr.markForCheck();
        }
      });
  }

  /** Show the "complete your profile" banner when there is no profile or no calorie target. */
  get showProfileBanner(): boolean {
    return !this.profileLoading && !this.profileError && !this.calorieTarget;
  }

  get calorieTarget(): number {
    return this.profile?.dailyCalorieTarget ?? 0;
  }

  get caloriesConsumed(): number {
    return this.nutrition?.totalCalories ?? 0;
  }

  get remainingCalories(): number {
    return this.calorieTarget - this.caloriesConsumed;
  }

  get calorieProgress(): number {
    if (this.calorieTarget <= 0) {
      return 0;
    }
    return Math.min((this.caloriesConsumed / this.calorieTarget) * 100, 100);
  }

  /**
   * Macro bars show each macro's share of today's total macro grams.
   * There are no macro targets in the profile, so we don't invent them here.
   */
  macroShare(value: number | null | undefined): number {
    const total = (this.nutrition?.protein ?? 0)
      + (this.nutrition?.carbohydrates ?? 0)
      + (this.nutrition?.fat ?? 0);

    return total > 0 ? ((value ?? 0) / total) * 100 : 0;
  }

  get mealGroups(): MealGroup[] {
    return MEAL_TYPES.map(({ type, label }) => {
      const meals = groupMealsByDateAndType(
        this.todayMeals.filter(meal => meal.mealType?.toUpperCase() === type));
      return {
        type,
        label,
        meals,
        totalCalories: meals.reduce((sum, meal) => sum + (meal.totalCalories ?? 0), 0)
      };
    });
  }

  private getLocalDate(): string {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private getGreeting(): string {
    const hour = new Date().getHours();
    if (hour < 12) {
      return 'Good morning';
    }
    if (hour < 17) {
      return 'Good afternoon';
    }
    return 'Good evening';
  }
}

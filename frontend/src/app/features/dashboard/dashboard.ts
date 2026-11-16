import {Component, OnInit, inject, DestroyRef, ChangeDetectorRef} from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ProfileService, UserProfile } from '../../core/services/profile.service';
import {MealService, MealResponse, DailyNutritionResponse} from '../meals/meal.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {

  private profileService = inject(ProfileService);
  private mealService = inject(MealService);
  private destroyRef = inject(DestroyRef);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  profile: UserProfile | null = null;

  todayDate = this.getLocalDate();
  todayLabel = new Intl.DateTimeFormat('en-IN', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric'
  }).format(new Date());

  todayMeals: MealResponse[] = [];
  nutrition: DailyNutritionResponse | null = null;

  profileLoading = true;
  mealsLoading = true;
  nutritionLoading = true;

  profileError = '';
  mealsError = '';
  nutritionError = '';

  // Kept temporarily for compatibility with the existing dashboard template.
  loading = true;
  error = '';

  isSidebarOpen = false;

  ngOnInit(): void {
    this.loadProfile();
    this.loadTodayMeals();
    this.loadTodayNutrition();
  }

  private getLocalDate(): string {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  private loadProfile(): void {
    this.profileService.getProfile()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.profile = profile;
          this.profileLoading = false;
          this.loading = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          console.error('Failed to load profile:', error);
          this.profileError = 'Unable to load your profile.';
          this.error = this.profileError;
          this.profileLoading = false;
          this.loading = false;
          this.cdr.markForCheck();
        }
      });
  }

  private loadTodayMeals(): void {
    this.mealService.getMeals()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (meals) => {
          this.todayMeals = (meals ?? []).filter(
            meal => meal.mealDate === this.todayDate
          );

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

  get calorieProgress(): number {
    const target = this.profile?.dailyCalorieTarget ?? 0;
    const calories = this.nutrition?.totalCalories ?? 0;

    if (target <= 0) {
      return 0;
    }

    return Math.min((calories / target) * 100, 100);
  }

  get macroTotalGrams(): number {
    if (!this.nutrition) {
      return 0;
    }

    return (
      (this.nutrition.protein ?? 0) +
      (this.nutrition.carbohydrates ?? 0) +
      (this.nutrition.fat ?? 0)
    );
  }

  macroShare(value: number | null | undefined): number {
    if (this.macroTotalGrams <= 0) {
      return 0;
    }

    return ((value ?? 0) / this.macroTotalGrams) * 100;
  }

  get groupedMeals(): { type: string; meals: MealResponse[] }[] {
    const mealTypes = ['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'];

    return mealTypes
      .map(type => ({
        type,
        meals: this.todayMeals.filter(
          meal => meal.mealType?.toUpperCase() === type
        )
      }))
      .filter(group => group.meals.length > 0);
  }

  toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  closeSidebar(): void {
    this.isSidebarOpen = false;
  }

  onLogout(): void {
    localStorage.removeItem('token');
    this.router.navigate(['/login']);
  }
}

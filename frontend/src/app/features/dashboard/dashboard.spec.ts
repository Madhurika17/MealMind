import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';

import { DashboardComponent } from './dashboard';
import { ProfileService, UserProfile } from '../../core/services/profile.service';
import { DailyNutritionResponse, MealResponse, MealService } from '../meals/meal.service';

function today(): string {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
}

function meal(id: number, mealType: string, totalCalories: number, createdAt: string, mealDate = today()): MealResponse {
  return {
    id, mealType, mealDate, inputType: 'MANUAL', totalCalories, createdAt,
    items: [{ id: id * 10, foodName: `Food ${id}`, quantity: 1, unit: 'piece', calories: totalCalories }]
  };
}

describe('DashboardComponent', () => {
  let fixture: ComponentFixture<DashboardComponent>;
  let component: DashboardComponent;

  async function setup(options: {
    profile$?: Observable<UserProfile>;
    meals?: MealResponse[];
    nutrition?: DailyNutritionResponse;
  }): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideRouter([]),
        { provide: ProfileService, useValue: { getProfile: () => options.profile$ ?? of(profile(2000)) } },
        {
          provide: MealService,
          useValue: {
            getMeals: () => of(options.meals ?? []),
            getDailyNutrition: () => of(options.nutrition ?? nutrition(0))
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  }

  const profile = (dailyCalorieTarget: number | null): UserProfile => ({
    name: 'Asha', age: 28, heightCm: 160, weightKg: 55, dietPreference: 'VEGETARIAN', dailyCalorieTarget
  });

  const nutrition = (totalCalories: number): DailyNutritionResponse => ({
    date: today(), totalCalories, protein: 30, carbohydrates: 50, fat: 20, fibre: 8
  });

  it('calculates remaining calories and capped progress against the target', async () => {
    await setup({ nutrition: nutrition(500) });

    expect(component.remainingCalories).toBe(1500);
    expect(component.calorieProgress).toBe(25);
  });

  it('reports going over target and caps the progress bar at 100%', async () => {
    await setup({ nutrition: nutrition(2500) });

    expect(component.remainingCalories).toBe(-500);
    expect(component.calorieProgress).toBe(100);
  });

  it('splits macros by share of total grams', async () => {
    await setup({ nutrition: nutrition(500) });

    expect(component.macroShare(30)).toBe(30);
    expect(component.macroShare(50)).toBe(50);
    expect(component.macroShare(20)).toBe(20);
  });

  it('combines same-type meals into one card with a summed subtotal and ignores other days', async () => {
    await setup({
      meals: [
        meal(1, 'DINNER', 300, '2026-12-10T19:00:00'),
        meal(2, 'DINNER', 200, '2026-12-10T21:00:00'),
        meal(3, 'BREAKFAST', 250, '2026-12-10T08:00:00'),
        meal(4, 'LUNCH', 999, '2026-12-09T13:00:00', '2000-01-01')
      ]
    });

    const dinner = component.mealGroups.find(group => group.type === 'DINNER')!;
    expect(dinner.meals).toHaveLength(1);
    expect(dinner.meals[0].items).toHaveLength(2);
    expect(dinner.totalCalories).toBe(500);
    expect(component.mealGroups.find(group => group.type === 'LUNCH')!.meals).toHaveLength(0);
  });

  it('shows the profile banner when there is no profile (404)', async () => {
    await setup({ profile$: throwError(() => new HttpErrorResponse({ status: 404 })) });

    expect(component.profileMissing).toBe(true);
    expect(component.showProfileBanner).toBe(true);
    expect(component.profileLoading).toBe(false);
  });

  it('shows the banner when the profile has no calorie target', async () => {
    await setup({ profile$: of(profile(null)) });

    expect(component.profileMissing).toBe(false);
    expect(component.showProfileBanner).toBe(true);
  });
});

import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/services/api.service';

export interface MealItemRequest {
  foodId?: number;
  recipeId?: number;
  quantity: number;
  unit?: string;
}

export interface MealRequest {
  mealType: string;
  mealDate: string;
  inputType: string;
  rawInput?: string;
  items: MealItemRequest[];
}

export interface MealItemResponse {
  id: number;
  foodId?: number;
  foodName?: string;
  recipeId?: number;
  recipeName?: string;
  description?: string;
  quantity: number;
  unit?: string;
  estimatedGrams?: number;
  calories?: number;
  protein?: number;
  carbohydrates?: number;
  fat?: number;
  confidenceScore?: number;
}

export interface MealResponse {
  id: number;
  mealType: string;
  mealDate: string;
  inputType: string;
  rawInput?: string;
  totalCalories: number;
  createdAt: string;
  items: MealItemResponse[];
}

export interface FoodResponse {
  id: number;
  name: string;
  category?: string;
  servingUnit: string;
  servingQuantity: number;
  calories: number;
  protein: number;
  carbohydrates: number;
  fat: number;
  source?: string;
}

@Injectable({
  providedIn: 'root'
})
export class MealService {

  private readonly api = inject(ApiService);

  createMeal(request: MealRequest): Observable<MealResponse> {
    return this.api.post<MealResponse>('/meals', request);
  }

  getMeals(): Observable<MealResponse[]> {
    return this.api.get<MealResponse[]>('/meals');
  }

  getMeal(mealId: number): Observable<MealResponse> {
    return this.api.get<MealResponse>(`/meals/${mealId}`);
  }
  searchFoods(query: string): Observable<FoodResponse[]> {
    return this.api.get<FoodResponse[]>(
        `/foods/search?query=${encodeURIComponent(query)}`);
  }  

  getFoods(): Observable<FoodResponse[]> {
    return this.api.get<FoodResponse[]>('/foods');
  }
}
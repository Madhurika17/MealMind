import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface MealItem {
  foodName: string;
  quantity: number;
  unit: string;
}

interface Meal {
  mealType: string;
  mealDate: string;
  items: MealItem[];
}

@Component({
  selector: 'app-meal-log',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './meal-log.html',
  styleUrl: './meal-log.css'
})
export class MealLog {

  mealType = 'BREAKFAST';
  foodName = '';
  quantity: number | null = null;
  unit = 'pieces';

  meals: Meal[] = [];

  addFood(): void {
    if (!this.foodName.trim() || this.quantity === null || this.quantity <= 0) {
      return;
    }

    let meal = this.meals.find(
      meal => meal.mealType === this.mealType
    );

    if (!meal) {
      meal = {
        mealType: this.mealType,
        mealDate: new Date().toISOString().split('T')[0],
        items: []
      };

      this.meals.push(meal);
    }

    meal.items.push({
      foodName: this.foodName.trim(),
      quantity: this.quantity,
      unit: this.unit
    });

    this.foodName = '';
    this.quantity = null;
  }

  removeFood(meal: Meal, index: number): void {
    meal.items.splice(index, 1);

    if (meal.items.length === 0) {
      this.meals = this.meals.filter(item => item !== meal);
    }
  }
}
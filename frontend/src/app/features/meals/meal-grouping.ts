import { MealResponse } from './meal.service';

/**
 * One card per meal type per day. Combines any meals that share a date and type
 * (e.g. duplicates saved before the backend started merging them).
 */
export interface GroupedMeal extends MealResponse {
  /** Ids of every stored meal in this group; the first is the primary (oldest) meal. */
  memberIds: number[];
}

/** Largest quantity per item; mirrors the backend limit on MealItemRequest.quantity. */
export const MAX_QUANTITY = 5000;

const MEAL_TYPE_ORDER = ['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'];

export function mealKey(mealDate: string, mealType: string): string {
  return `${mealDate}|${(mealType ?? '').toUpperCase()}`;
}

function typeRank(mealType: string): number {
  const index = MEAL_TYPE_ORDER.indexOf((mealType ?? '').toUpperCase());
  return index === -1 ? MEAL_TYPE_ORDER.length : index;
}

/** Returns grouped meals sorted by date (newest first), then Breakfast → Lunch → Dinner → Snack. */
export function groupMealsByDateAndType(meals: MealResponse[]): GroupedMeal[] {
  const groups = new Map<string, MealResponse[]>();

  for (const meal of meals) {
    const key = mealKey(meal.mealDate, meal.mealType);
    groups.set(key, [...(groups.get(key) ?? []), meal]);
  }

  const grouped: GroupedMeal[] = [];

  for (const members of groups.values()) {
    const ordered = [...members].sort((a, b) => (a.createdAt ?? '').localeCompare(b.createdAt ?? ''));
    const primary = ordered[0];
    const rawInputs = ordered.map(meal => meal.rawInput).filter((text): text is string => !!text);

    grouped.push({
      ...primary,
      items: ordered.flatMap(meal => meal.items ?? []),
      totalCalories: ordered.reduce((sum, meal) => sum + Number(meal.totalCalories || 0), 0),
      rawInput: rawInputs.length ? rawInputs.join('\n') : primary.rawInput,
      memberIds: ordered.map(meal => meal.id)
    });
  }

  return grouped.sort((a, b) =>
    b.mealDate.localeCompare(a.mealDate) || typeRank(a.mealType) - typeRank(b.mealType));
}

/** Finds the stored meal new items should be added to, matching the backend's choice (oldest first). */
export function findPrimaryMeal(meals: MealResponse[], mealDate: string, mealType: string): MealResponse | undefined {
  const key = mealKey(mealDate, mealType);
  return meals
    .filter(meal => mealKey(meal.mealDate, meal.mealType) === key)
    .sort((a, b) => (a.createdAt ?? '').localeCompare(b.createdAt ?? ''))[0];
}

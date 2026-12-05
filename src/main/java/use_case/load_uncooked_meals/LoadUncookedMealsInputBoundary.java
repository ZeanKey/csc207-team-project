package use_case.load_uncooked_meals;

import entity.MealPlan;
import entity.MealSlot;
import java.time.LocalDate;
import java.util.List;

/** Loads the pending meals for the Cook page. */
public interface LoadUncookedMealsInputBoundary {
  /** Loads the uncooked meals for the current week. */
  void execute();

  /** Reads the meal plan for a given week. */
  interface DataAccess {
    MealPlan loadMealPlan(LocalDate weekStart);
  }

  /** Presents the pending meals or a loading error. */
  interface OutputBoundary {
    void showMeals(List<PendingMeal> meals);

    void showMealsError(String message);
  }

  /** Identifies the selected meal and provides its display name. */
  record PendingMeal(LocalDate weekStart, MealSlot slot, String recipeId, String recipeName) {}
}

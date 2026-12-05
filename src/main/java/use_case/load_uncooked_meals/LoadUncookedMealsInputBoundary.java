package use_case.load_uncooked_meals;

import entity.MealPlan;
import entity.MealSlot;
import java.time.LocalDate;
import java.util.List;

/** Loads the pending meals for the Cook page. */
public interface LoadUncookedMealsInputBoundary {
  /** Loads and presents the current week's uncooked meals. */
  void execute();

  /** Supplies the saved meal plan for a week. */
  interface DataAccess {
    MealPlan loadMealPlan(LocalDate weekStart);
  }

  /** Presents pending meals or a loading error. */
  interface OutputBoundary {
    void showMeals(List<PendingMeal> meals);

    void showMealsError(String message);
  }

  /** Identifies the selected meal and provides its display name. */
  record PendingMeal(LocalDate weekStart, MealSlot slot, String recipeId, String recipeName) {}
}

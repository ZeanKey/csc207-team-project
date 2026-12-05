package interfaceadapter.cooking;

import entity.IngredientName;
import java.util.Map;
import usecase.completemeal.CompleteMealInputBoundary;
import usecase.completemeal.CompleteMealInputData;
import usecase.completemeal.CompleteMealInputData.StockChoice;
import usecase.loadcookinghistory.LoadCookingHistoryInputBoundary;
import usecase.loaduncookedmeals.LoadUncookedMealsInputBoundary;
import usecase.loaduncookedmeals.LoadUncookedMealsInputBoundary.PendingMeal;
import usecase.preparechecklist.PrepareChecklistInputBoundary;

/** Connects the Cook and History screens to their input boundaries. */
public final class CookingController {
  private final LoadUncookedMealsInputBoundary loadMeals;
  private final PrepareChecklistInputBoundary prepareChecklist;
  private final CompleteMealInputBoundary completeMeal;
  private final LoadCookingHistoryInputBoundary loadHistory;

  /** Connects the Cooking page to the use cases for meals, checklists, completion, and history. */
  public CookingController(
      LoadUncookedMealsInputBoundary loadMeals,
      PrepareChecklistInputBoundary prepareChecklist,
      CompleteMealInputBoundary completeMeal,
      LoadCookingHistoryInputBoundary loadHistory) {
    this.loadMeals = loadMeals;
    this.prepareChecklist = prepareChecklist;
    this.completeMeal = completeMeal;
    this.loadHistory = loadHistory;
  }

  /** Loads the current week's uncooked meals. */
  public void loadMeals() {
    loadMeals.execute();
  }

  /** Loads the ingredient checklist for the selected meal. */
  public void prepareChecklist(PendingMeal meal) {
    prepareChecklist.execute(meal.weekStart(), meal.slot(), meal.recipeId());
  }

  /** Submits the selected meal and the user's stock choices for completion. */
  public void completeMeal(PendingMeal meal, Map<IngredientName, StockChoice> choices) {
    completeMeal.execute(
        new CompleteMealInputData(meal.weekStart(), meal.slot(), meal.recipeId(), choices));
  }

  /** Loads the recorded cooking history. */
  public void loadHistory() {
    loadHistory.execute();
  }
}

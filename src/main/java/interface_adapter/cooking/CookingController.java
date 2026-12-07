package interface_adapter.cooking;

import entity.IngredientName;
import use_case.complete_meal.CompleteMealInputBoundary;
import use_case.complete_meal.CompleteMealInputData;
import use_case.complete_meal.CompleteMealInputData.StockChoice;
import use_case.load_cooking_history.LoadCookingHistoryInputBoundary;
import use_case.load_uncooked_meals.LoadUncookedMealsInputBoundary;
import use_case.load_uncooked_meals.LoadUncookedMealsInputBoundary.PendingMeal;
import use_case.prepare_checklist.PrepareChecklistInputBoundary;

import java.util.Map;

/** Connects the Cook and History screens to their input boundaries. */
public final class CookingController {
    private final LoadUncookedMealsInputBoundary loadMeals;
    private final PrepareChecklistInputBoundary prepareChecklist;
    private final CompleteMealInputBoundary completeMeal;
    private final LoadCookingHistoryInputBoundary loadHistory;

    /**
     * Connects both Cooking screens to their use cases.
     *
     * @param loadMeals loads the pending meal list
     * @param prepareChecklist loads the ingredients for confirmation
     * @param completeMeal confirms the meal and fridge updates
     * @param loadHistory loads completed meals
     */
    public CookingController(LoadUncookedMealsInputBoundary loadMeals,
                             PrepareChecklistInputBoundary prepareChecklist,
                             CompleteMealInputBoundary completeMeal,
                             LoadCookingHistoryInputBoundary loadHistory) {
        this.loadMeals = loadMeals;
        this.prepareChecklist = prepareChecklist;
        this.completeMeal = completeMeal;
        this.loadHistory = loadHistory;
    }

    /** Requests the current week's pending meals. */
    public void loadMeals() {
        loadMeals.execute();
    }

    /**
     * Requests the ingredient checklist for the selected meal.
     *
     * @param meal the meal selected in the pending list
     */
    public void prepareChecklist(PendingMeal meal) {
        prepareChecklist.execute(meal.weekStart(), meal.slot(), meal.recipeId());
    }

    /**
     * Submits the meal and its stock choices.
     *
     * @param meal the meal shown in the confirmation dialog
     * @param choices the user's choices for the ingredients in the fridge
     */
    public void completeMeal(PendingMeal meal, Map<IngredientName, StockChoice> choices) {
        completeMeal.execute(new CompleteMealInputData(
                meal.weekStart(), meal.slot(), meal.recipeId(), choices));
    }

    /** Requests the completed meals for History. */
    public void loadHistory() {
        loadHistory.execute();
    }
}

package use_case.load_uncooked_meals;

import entity.MealPlan;
import entity.MealSlot;

import java.time.LocalDate;
import java.util.List;

/** Loads the pending meals for the Cook page. */
public interface LoadUncookedMealsInputBoundary {
    /** Loads and presents the pending meals for this week. */
    void execute();

    /** Looks up the plan used to build the pending list. */
    interface DataAccess {
        /**
         * Loads the plan for the specified week.
         *
         * @param weekStart the Monday of the requested week
         * @return the saved plan, or null if none exists
         */
        MealPlan loadMealPlan(LocalDate weekStart);
    }

    /** Shows the pending list or reports a read failure. */
    interface OutputBoundary {
        /**
         * Displays the meals left to cook.
         *
         * @param meals this week's uncooked meals
         */
        void showMeals(List<PendingMeal> meals);

        /**
         * Reports that the meal plan could not be loaded.
         *
         * @param message the error to display
         */
        void showMealsError(String message);
    }

    /**
     * Identifies the selected meal and provides its display name.
     *
     * @param weekStart the Monday of the planned week
     * @param slot the day and meal type
     * @param recipeId the ID used to check that the slot still has the same recipe
     * @param recipeName the name shown in the pending list
     */
    record PendingMeal(LocalDate weekStart, MealSlot slot, String recipeId, String recipeName) {
    }
}

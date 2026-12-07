package use_case.prepare_checklist;

import entity.IngredientName;
import entity.MealPlan;
import entity.MealSlot;
import entity.Pantry;
import entity.StockLevel;

import java.time.LocalDate;
import java.util.List;

/** Prepares the ingredient choices for a selected meal. */
public interface PrepareChecklistInputBoundary {
    /**
     * Looks up the meal and prepares its ingredient checklist.
     *
     * @param weekStart the Monday of the planned week
     * @param slot the day and meal type selected in Cook
     * @param recipeId the recipe ID shown in the pending list
     */
    void execute(LocalDate weekStart, MealSlot slot, String recipeId);

    /** Reads the meal plan and fridge for the checklist. */
    interface DataAccess {
        /**
         * Loads the plan for the selected week.
         *
         * @param weekStart the Monday of the requested week
         * @return the saved plan, or null if none exists
         */
        MealPlan loadMealPlan(LocalDate weekStart);

        /**
         * Reads the current fridge inventory.
         *
         * @return the pantry used to match ingredients
         */
        Pantry loadPantry();
    }

    /** Shows the ingredient checklist or a validation error. */
    interface OutputBoundary {
        /**
         * Displays the ingredient checklist.
         *
         * @param items the recipe ingredients and their current stock levels
         */
        void showChecklist(List<ChecklistItem> items);

        /**
         * Reports that the checklist could not be prepared.
         *
         * @param message the error to display
         * @param refreshRequired whether to reload the pending meal list
         */
        void showChecklistError(String message, boolean refreshRequired);
    }

    /**
     * One ingredient displayed on the checklist.
     *
     * @param name the ingredient name
     * @param measure the amount shown in the recipe
     * @param stockLevel the fridge stock, or null when the ingredient is absent
     */
    record ChecklistItem(IngredientName name, String measure, StockLevel stockLevel) {
        /**
         * Checks whether the user can update this ingredient.
         *
         * @return true if the ingredient is in the fridge
         */
        public boolean inPantry() {
            return stockLevel != null;
        }
    }
}

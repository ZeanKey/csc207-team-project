package use_case.remove_planned_meal;

import entity.MealPlan;

import java.time.LocalDate;

/**
 * Reads and saves meal plans for removing a meal. Implemented by the meal plan DAO.
 */
public interface RemovePlannedMealDataAccessInterface {

    /**
     * Returns the meal plan for the given week, or null if none is saved.
     *
     * @param weekStart the Monday that starts the week
     * @return the saved meal plan, or null
     * @throws IllegalStateException if the saved meal plans cannot be read
     */
    MealPlan getMealPlan(LocalDate weekStart);

    /**
     * Saves a meal plan, replacing any plan already saved for the same week.
     *
     * @param mealPlan the plan to save
     * @throws IllegalStateException if the meal plan cannot be saved
     */
    void saveMealPlan(MealPlan mealPlan);
}

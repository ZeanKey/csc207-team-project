package use_case.add_to_meal_plan;

import entity.MealPlan;

import java.time.LocalDate;

/**
 * Reads and saves the meal plan a recipe is added to.
 */
public interface AddToMealPlanDataAccessInterface {
    /**
     * Returns the saved meal plan of a week.
     *
     * @param weekStart the Monday that starts the week
     * @return the saved meal plan, or null if nothing is saved for that week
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

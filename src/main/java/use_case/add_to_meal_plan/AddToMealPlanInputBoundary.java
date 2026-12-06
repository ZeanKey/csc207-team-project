package use_case.add_to_meal_plan;

/**
 * Adds the recipe the user is looking at to a slot of the current week.
 */
public interface AddToMealPlanInputBoundary {
    /**
     * Adds the recipe and presents the result or an error.
     *
     * @param inputData the recipe and the slot
     */
    void execute(AddToMealPlanInputData inputData);
}

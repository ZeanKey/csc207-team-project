package use_case.add_to_meal_plan;

/**
 * Presents the result of adding a recipe to the meal plan.
 */
public interface AddToMealPlanOutputBoundary {
    /**
     * Presents a recipe that was added.
     *
     * @param outputData the recipe and the slot it was added to
     */
    void prepareSuccessView(AddToMealPlanOutputData outputData);

    /**
     * Presents why the recipe was not added.
     *
     * @param message the error message to display
     */
    void prepareFailView(String message);
}

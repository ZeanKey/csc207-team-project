package use_case.view_recipe;

/**
 * Presents a recipe's details or an actionable error.
 */
public interface ViewRecipeOutputBoundary {
    /**
     * Presents the details of the opened recipe.
     *
     * @param outputData the recipe details
     */
    void prepareSuccessView(ViewRecipeOutputData outputData);

    /**
     * Presents a failure to open the recipe.
     *
     * @param message the error message to display
     */
    void prepareFailView(String message);
}

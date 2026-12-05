package use_case.view_recipe;

/**
 * Opens a recipe and presents its details.
 */
public interface ViewRecipeInputBoundary {
    /**
     * Loads the requested recipe and presents its details or an error.
     *
     * @param inputData the recipe to open
     */
    void execute(ViewRecipeInputData inputData);
}

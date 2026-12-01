package use_case.view_recipe;

/**
 * The recipe the user chose to open.
 */
public final class ViewRecipeInputData {
    private final String recipeId;

    /**
     * Creates a request to open a recipe. Validation is performed by the interactor.
     *
     * @param recipeId the source-qualified recipe identifier; may be null
     */
    public ViewRecipeInputData(String recipeId) {
        this.recipeId = recipeId;
    }

    /**
     * Returns the identifier of the recipe to open.
     *
     * @return the identifier, or null if none was supplied
     */
    public String getRecipeId() {
        return recipeId;
    }
}

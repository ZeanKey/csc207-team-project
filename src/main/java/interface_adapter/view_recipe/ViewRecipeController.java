package interface_adapter.view_recipe;

import use_case.view_recipe.ViewRecipeInputBoundary;
import use_case.view_recipe.ViewRecipeInputData;

import java.util.Objects;

/**
 * Adapts a view's request to open a recipe to the use case.
 */
public final class ViewRecipeController {
    private final ViewRecipeInputBoundary interactor;

    /**
     * Creates a controller for the view recipe use case.
     *
     * @param interactor the view recipe input boundary
     * @throws NullPointerException if interactor is null
     */
    public ViewRecipeController(ViewRecipeInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Passes a request to open a recipe to the use case.
     *
     * @param recipeId the identifier of the chosen search result; may be null
     */
    public void execute(String recipeId) {
        interactor.execute(new ViewRecipeInputData(recipeId));
    }
}

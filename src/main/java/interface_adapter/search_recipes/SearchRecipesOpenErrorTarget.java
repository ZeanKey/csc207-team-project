package interface_adapter.search_recipes;

import interface_adapter.view_recipe.RecipeOpenErrorTarget;

import java.util.Objects;

/**
 * Shows errors from opening a recipe on the Recipes page, under the search
 * results, which are kept.
 */
public final class SearchRecipesOpenErrorTarget implements RecipeOpenErrorTarget {
    private final SearchRecipesViewModel viewModel;

    /**
     * Creates an error target for the Recipes page.
     *
     * @param viewModel the model of the Recipes page
     * @throws NullPointerException if viewModel is null
     */
    public SearchRecipesOpenErrorTarget(SearchRecipesViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Keeps the search results and shows the message under them.
     *
     * @param message the error message to display
     */
    @Override
    public void showOpenError(String message) {
        final SearchRecipesState state = new SearchRecipesState();
        state.setResults(viewModel.getState().getResults());
        state.setMessage(message);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}

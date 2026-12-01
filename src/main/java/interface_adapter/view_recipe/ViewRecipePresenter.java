package interface_adapter.view_recipe;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeIngredientViewData;
import interface_adapter.search_recipes.SearchRecipesState;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import use_case.view_recipe.RecipeIngredientOutputData;
import use_case.view_recipe.ViewRecipeOutputBoundary;
import use_case.view_recipe.ViewRecipeOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The Presenter for the View Recipe use case, opened from the Recipes page.
 * On success it shows the details page with "Back" returning to the Recipes
 * page; on failure it stays on the Recipes page and shows the error there.
 */
public final class ViewRecipePresenter implements ViewRecipeOutputBoundary {
    private final RecipeDetailViewModel viewModel;
    private final SearchRecipesViewModel searchViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a presenter for the recipe details page.
     *
     * @param viewModel the model receiving the details
     * @param searchViewModel the model of the Recipes page, which receives errors
     * @param viewManagerModel the model that switches between pages
     * @throws NullPointerException if any model is null
     */
    public ViewRecipePresenter(RecipeDetailViewModel viewModel,
                               SearchRecipesViewModel searchViewModel,
                               ViewManagerModel viewManagerModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
        this.searchViewModel = Objects.requireNonNull(searchViewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
    }

    /**
     * Shows the opened recipe on the details page.
     *
     * @param outputData the recipe details
     */
    @Override
    public void prepareSuccessView(ViewRecipeOutputData outputData) {
        final List<RecipeIngredientViewData> ingredients = new ArrayList<>();
        for (RecipeIngredientOutputData ingredient : outputData.getIngredients()) {
            ingredients.add(new RecipeIngredientViewData(
                    ingredient.getName(), ingredient.getMeasure()));
        }
        final RecipeDetailState state = new RecipeDetailState();
        state.setSnapshotHandle(outputData.getSnapshotHandle());
        state.setName(outputData.getName());
        state.setCategory(outputData.getCategory());
        state.setArea(outputData.getArea());
        state.setInstructions(outputData.getInstructions());
        state.setThumbnailUrl(outputData.getThumbnail() == null
                ? "" : outputData.getThumbnail().toString());
        state.setIngredients(ingredients);
        state.setReturnViewName(SearchRecipesViewModel.VIEW_NAME);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        viewManagerModel.setState(RecipeDetailViewModel.VIEW_NAME);
        viewManagerModel.firePropertyChanged();
    }

    /**
     * Keeps the search results and shows the error message under them,
     * without leaving the Recipes page.
     *
     * @param message the error message to display
     */
    @Override
    public void prepareFailView(String message) {
        final SearchRecipesState state = new SearchRecipesState();
        state.setResults(searchViewModel.getState().getResults());
        state.setMessage(message);
        searchViewModel.setState(state);
        searchViewModel.notifyStateChanged();
    }
}

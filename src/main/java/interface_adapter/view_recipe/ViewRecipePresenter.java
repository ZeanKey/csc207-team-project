package interface_adapter.view_recipe;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeIngredientViewData;
import use_case.view_recipe.RecipeIngredientOutputData;
import use_case.view_recipe.ViewRecipeOutputBoundary;
import use_case.view_recipe.ViewRecipeOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The Presenter for the View Recipe use case. Each page that opens recipes
 * gets its own presenter, set up with that page: on success it shows the
 * details page with "Back" returning to that page; on failure it stays on
 * that page and lets it show the error.
 */
public final class ViewRecipePresenter implements ViewRecipeOutputBoundary {
    private final RecipeDetailViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final String returnViewName;
    private final RecipeOpenErrorTarget errorTarget;

    /**
     * Creates a presenter for recipes opened from one page.
     *
     * @param viewModel the model receiving the details
     * @param viewManagerModel the model that switches between pages
     * @param returnViewName the page that opens recipes, where "Back" returns to
     * @param errorTarget shows errors on that page
     * @throws NullPointerException if any argument is null
     */
    public ViewRecipePresenter(RecipeDetailViewModel viewModel,
                               ViewManagerModel viewManagerModel,
                               String returnViewName,
                               RecipeOpenErrorTarget errorTarget) {
        this.viewModel = Objects.requireNonNull(viewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.returnViewName = Objects.requireNonNull(returnViewName);
        this.errorTarget = Objects.requireNonNull(errorTarget);
    }

    /**
     * Shows the opened recipe on the details page, but only if the user is
     * still on the page it was opened from. Otherwise the result is dropped
     * and neither the details nor the visible page change.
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
        state.setReturnViewName(returnViewName);
        // The recipe loads in the background, so the user may have left the
        // page it was opened from. Checking and switching while holding the
        // view manager model's lock means no other switch can happen in between.
        synchronized (viewManagerModel) {
            if (!returnViewName.equals(viewManagerModel.getState())) {
                return;
            }
            viewModel.setState(state);
            viewModel.notifyStateChanged();
            viewManagerModel.setState(RecipeDetailViewModel.VIEW_NAME);
            viewManagerModel.firePropertyChanged();
        }
    }

    /**
     * Stays on the page the recipe was opened from and shows the error there.
     *
     * @param message the error message to display
     */
    @Override
    public void prepareFailView(String message) {
        errorTarget.showOpenError(message);
    }
}

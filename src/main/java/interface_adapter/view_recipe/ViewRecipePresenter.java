package interface_adapter.view_recipe;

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
 * The Presenter for the View Recipe use case.
 */
public final class ViewRecipePresenter implements ViewRecipeOutputBoundary {
    private final RecipeDetailViewModel viewModel;

    /**
     * Creates a presenter for the recipe details view model.
     *
     * @param viewModel the model receiving the details
     * @throws NullPointerException if viewModel is null
     */
    public ViewRecipePresenter(RecipeDetailViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Shows the opened recipe.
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
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    /**
     * Clears the previous recipe and shows the error message.
     *
     * @param message the error message to display
     */
    @Override
    public void prepareFailView(String message) {
        final RecipeDetailState state = new RecipeDetailState();
        state.setMessage(message);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}

package interface_adapter.add_to_meal_plan;

import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import use_case.add_to_meal_plan.AddToMealPlanOutputBoundary;
import use_case.add_to_meal_plan.AddToMealPlanOutputData;

import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

/**
 * Shows the result of "Add to plan" as a message on the details page, which
 * keeps showing the same recipe.
 */
public final class AddToMealPlanPresenter implements AddToMealPlanOutputBoundary {
    private final RecipeDetailViewModel viewModel;

    /**
     * Creates a presenter for the details page.
     *
     * @param viewModel the details page's view model
     * @throws NullPointerException if viewModel is null
     */
    public AddToMealPlanPresenter(RecipeDetailViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Confirms where the recipe was added, e.g. "Added Soup to Monday dinner."
     *
     * @param outputData the recipe and the slot it was added to
     */
    @Override
    public void prepareSuccessView(AddToMealPlanOutputData outputData) {
        showMessage("Added " + outputData.getRecipeName() + " to "
                + outputData.getDay().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " "
                + outputData.getMealType().toLowerCase(Locale.ROOT) + ".");
    }

    /**
     * Shows why the recipe was not added.
     *
     * @param message the error message to display
     */
    @Override
    public void prepareFailView(String message) {
        showMessage(message);
    }

    private void showMessage(String message) {
        final RecipeDetailState state = viewModel.getState();
        state.setMessage(message);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}

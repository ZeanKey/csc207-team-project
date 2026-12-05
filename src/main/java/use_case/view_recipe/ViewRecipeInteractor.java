package use_case.view_recipe;

import entity.Recipe;
import entity.RecipeIngredient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Loads a recipe, keeps a snapshot of it and presents its details.
 */
public final class ViewRecipeInteractor implements ViewRecipeInputBoundary {
    static final String NO_RECIPE_MESSAGE = "Please choose a recipe.";
    static final String LOAD_FAILED_MESSAGE =
            "The recipe service could not load this recipe. Please try again.";
    static final String NOT_FOUND_MESSAGE = "This recipe is no longer available.";

    private final ViewRecipeDataAccessInterface recipes;
    private final RecipeSnapshotDataAccessInterface snapshots;
    private final ViewRecipeOutputBoundary presenter;

    /**
     * Creates a view recipe interactor.
     *
     * @param recipes the source the recipe is loaded from
     * @param snapshots the store keeping the recipe the user is looking at
     * @param presenter the output boundary receiving the details
     * @throws NullPointerException if any dependency is null
     */
    public ViewRecipeInteractor(ViewRecipeDataAccessInterface recipes,
                                RecipeSnapshotDataAccessInterface snapshots,
                                ViewRecipeOutputBoundary presenter) {
        this.recipes = Objects.requireNonNull(recipes);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.presenter = Objects.requireNonNull(presenter);
    }

    /**
     * Loads the recipe, stores a snapshot of it and presents its details.
     * Invalid input, missing recipes and data access failures are presented as errors.
     *
     * @param inputData the recipe to open, or null for an invalid request
     * @throws NullPointerException if the data source returns a null optional
     */
    @Override
    public void execute(ViewRecipeInputData inputData) {
        if (inputData == null || inputData.getRecipeId() == null
                || inputData.getRecipeId().isBlank()) {
            presenter.prepareFailView(NO_RECIPE_MESSAGE);
            return;
        }
        final Optional<Recipe> loaded;
        try {
            loaded = recipes.findById(inputData.getRecipeId());
        }
        catch (IOException exception) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }
        if (loaded.isEmpty()) {
            presenter.prepareFailView(NOT_FOUND_MESSAGE);
            return;
        }
        final Recipe recipe = loaded.get();
        final String handle = snapshots.save(recipe);
        final List<RecipeIngredientOutputData> ingredients = new ArrayList<>();
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            final String measure = ingredient.getMeasureDescription();
            ingredients.add(new RecipeIngredientOutputData(
                    ingredient.getDisplayName(), measure == null ? "" : measure));
        }
        presenter.prepareSuccessView(new ViewRecipeOutputData(handle, recipe.getName(),
                recipe.getCategory(), recipe.getArea(), recipe.getInstruction(),
                recipe.getThumbnail(), ingredients));
    }
}

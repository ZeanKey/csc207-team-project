package use_case.view_recipe;

import entity.Recipe;

/**
 * Keeps the exact recipe a user is looking at, so later actions on the
 * details page (such as adding it to the meal plan) use the same data
 * instead of loading the recipe again.
 */
public interface RecipeSnapshotDataAccessInterface {
    /**
     * Stores a recipe and returns an opaque handle for it.
     *
     * @param recipe the recipe to keep
     * @return a new handle that identifies this snapshot
     * @throws NullPointerException if recipe is null
     */
    String save(Recipe recipe);
}

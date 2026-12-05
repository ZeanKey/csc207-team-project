package use_case.view_recipe;

import entity.Recipe;

import java.io.IOException;
import java.util.Optional;

/**
 * Loads the full details of one recipe from a recipe source.
 */
public interface ViewRecipeDataAccessInterface {
    /**
     * Loads a recipe by its identifier.
     *
     * @param recipeId non-null, source-qualified recipe identifier
     * @return the recipe, or an empty optional if this source has no such recipe
     * @throws IOException if the source cannot be accessed or its response is invalid
     * @throws NullPointerException if recipeId is null
     */
    Optional<Recipe> findById(String recipeId) throws IOException;
}

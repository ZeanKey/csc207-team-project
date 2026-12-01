package use_case.search_recipes;

import java.io.IOException;
import java.util.List;

/**
 * Searches a recipe source and returns one lightweight result per match.
 */
public interface SearchRecipesDataAccessInterface {
    /**
     * Searches for recipes by name.
     *
     * @param keyword non-null recipe name or search text
     * @return one result per matching recipe, or an empty list if none match
     * @throws IOException if the source cannot be accessed or its response is invalid
     * @throws NullPointerException if keyword is null
     */
    List<RecipeSearchResult> searchByName(String keyword) throws IOException;

    /**
     * Searches for recipes containing an ingredient.
     *
     * @param keyword non-null ingredient name
     * @return one result per matching recipe, or an empty list if none match
     * @throws IOException if the source cannot be accessed or its response is invalid
     * @throws NullPointerException if keyword is null
     */
    List<RecipeSearchResult> searchByIngredient(String keyword) throws IOException;
}

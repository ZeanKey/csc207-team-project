package interface_adapter.view_recipe;

/**
 * The page a recipe was opened from, which shows the error when the recipe
 * cannot be opened. Each page that opens recipes provides its own target.
 */
public interface RecipeOpenErrorTarget {
    /**
     * Shows why the recipe could not be opened, without leaving the page.
     *
     * @param message the error message to display
     */
    void showOpenError(String message);
}

package interface_adapter.recipe_detail;

/**
 * Listener notified when the recipe details state changes.
 */
public interface RecipeDetailViewModelListener {

    /**
     * The details state was updated. This may be called on any thread.
     */
    void stateChanged();
}

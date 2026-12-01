package interface_adapter.recipe_detail;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ViewModel for the recipe details page (use case 1b). Other use cases that
 * show a recipe can fill it with their own presenters and switch to
 * {@link #VIEW_NAME}.
 *
 * <p>Recipes are loaded off the Swing thread, so listeners may be notified
 * from a background thread; views are responsible for moving back to the
 * Swing thread before touching components.</p>
 */
public class RecipeDetailViewModel {

    public static final String VIEW_NAME = "recipe details";

    private final List<RecipeDetailViewModelListener> listeners =
            new CopyOnWriteArrayList<>();
    private volatile RecipeDetailState state = new RecipeDetailState();

    /**
     * Returns the current state.
     *
     * @return the state
     */
    public RecipeDetailState getState() {
        return state;
    }

    /**
     * Replaces the state without notifying listeners.
     *
     * @param state the new state
     */
    public void setState(RecipeDetailState state) {
        this.state = state;
    }

    /**
     * Registers a listener for state changes.
     *
     * @param listener the listener
     */
    public void addListener(RecipeDetailViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (RecipeDetailViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}

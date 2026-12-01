package interface_adapter.add_pantry_item;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the latest save outcome for the add dialog.
 */
public final class AddPantryItemViewModel {
    /**
     * The result the dialog uses to close after a save or display an error.
     *
     * @param saved whether the ingredient was saved
     * @param error the error to show, or an empty string
     */
    public record State(boolean saved, String error) {
    }

    private final List<Runnable> listeners = new ArrayList<>();
    private State state = new State(false, "");

    /**
     * Returns the current dialog result.
     *
     * @return the initial state or the latest save result
     */
    public State getState() {
        return state;
    }

    /**
     * Registers a listener to run after each save attempt has a result.
     *
     * @param listener the dialog listener
     */
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    void publish(State state) {
        this.state = state;
        List.copyOf(listeners).forEach(Runnable::run);
    }
}

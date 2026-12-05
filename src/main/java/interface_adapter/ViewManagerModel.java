package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Remembers which page is visible, by its view name (README "View
 * Architecture").
 *
 * <p>Same idea as ca-login's ViewManagerModel: whoever wants to switch pages
 * (the navigation bar, or a Presenter such as the one behind a "Back" button)
 * calls {@link #setState(String)} and then {@link #firePropertyChanged()}.
 * The ViewManager listens and shows that page.</p>
 *
 * <p>Thread-safe: pages may be switched from the Swing thread (navigation)
 * and from background threads (presenters of slow use cases). Every method
 * that reads or writes the state synchronizes on this model, so a caller that
 * needs several steps to happen together, such as "switch only if a given
 * page is still shown", can hold the lock with
 * {@code synchronized (viewManagerModel) { ... }}. Any new method that reads
 * or writes the state must synchronize on this model too.</p>
 */
public class ViewManagerModel {

    /** Name of the property that listeners receive when the page changes. */
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);
    private String state = "";

    /**
     * Returns the name of the page that should be visible.
     *
     * @return the view name, or an empty string before any page is shown
     */
    public synchronized String getState() {
        return state;
    }

    /**
     * Sets the name of the page that should be visible. Listeners are not
     * told until {@link #firePropertyChanged()} is called.
     *
     * @param viewName the view name of the page to show
     */
    public synchronized void setState(String viewName) {
        this.state = viewName;
    }

    /**
     * Tells every listener which page should now be visible. The state is
     * read under the lock; listeners are called after it is released, unless
     * the caller holds the lock itself.
     */
    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, getState());
    }

    /**
     * Registers a listener, usually the ViewManager.
     *
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}

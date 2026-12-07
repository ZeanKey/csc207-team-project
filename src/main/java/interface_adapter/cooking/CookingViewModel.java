package interface_adapter.cooking;

import use_case.load_cooking_history.LoadCookingHistoryInputBoundary.HistoryEntry;
import use_case.load_uncooked_meals.LoadUncookedMealsInputBoundary.PendingMeal;
import use_case.prepare_checklist.PrepareChecklistInputBoundary.ChecklistItem;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** Publishes the results displayed by Cook and History. */
public final class CookingViewModel {
    public static final String MEALS = "meals";
    public static final String CHECKLIST = "checklist";
    public static final String STATUS = "status";
    public static final String HISTORY = "history";

    /**
     * A status update for the Cook screen.
     *
     * @param message the status to display
     * @param reloadMeals whether to reload the pending meal list
     */
    public record Status(String message, boolean reloadMeals) {
    }

    private final PropertyChangeSupport events = new PropertyChangeSupport(this);
    private List<PendingMeal> meals = List.of();
    private List<ChecklistItem> checklist = List.of();
    private List<HistoryEntry> history = List.of();
    private String historyMessage = "";
    private Status status = new Status("", false);

    /**
     * Subscribes to changes in one Cooking property.
     *
     * @param property the name of the property to watch
     * @param listener the listener to notify
     */
    public void addListener(String property, PropertyChangeListener listener) {
        events.addPropertyChangeListener(property, listener);
    }

    /**
     * Returns the pending meals displayed in Cook.
     *
     * @return the current pending list
     */
    public List<PendingMeal> getMeals() {
        return meals;
    }

    void setMeals(List<PendingMeal> meals) {
        this.meals = List.copyOf(meals);
        events.firePropertyChange(MEALS, null, this.meals);
    }

    /**
     * Returns the ingredients for the confirmation dialog.
     *
     * @return the current ingredient checklist
     */
    public List<ChecklistItem> getChecklist() {
        return checklist;
    }

    void setChecklist(List<ChecklistItem> checklist) {
        this.checklist = List.copyOf(checklist);
        events.firePropertyChange(CHECKLIST, null, this.checklist);
    }

    /**
     * Returns the completed meals displayed in History.
     *
     * @return the current history list
     */
    public List<HistoryEntry> getHistory() {
        return history;
    }

    /**
     * Returns the message shown under the history list.
     *
     * @return the history message
     */
    public String getHistoryMessage() {
        return historyMessage;
    }

    void setHistory(List<HistoryEntry> entries, String message) {
        history = List.copyOf(entries);
        historyMessage = message;
        events.firePropertyChange(HISTORY, null, this.history);
    }

    /**
     * Returns the current Cook status.
     *
     * @return the status message and reload request
     */
    public Status getStatus() {
        return status;
    }

    void setStatus(String message, boolean reloadMeals) {
        status = new Status(message, reloadMeals);
        events.firePropertyChange(STATUS, null, status);
    }
}

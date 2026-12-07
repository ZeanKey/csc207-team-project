package use_case.load_cooking_history;

import entity.CookingRecord;

import java.time.LocalDate;
import java.util.List;

/** Loads completed meals for the history page. */
public interface LoadCookingHistoryInputBoundary {
    /** Loads the history and presents the result. */
    void execute();

    /** Supplies saved cooking records. */
    interface DataAccess {
        /**
         * Loads the saved cooking history.
         *
         * @return the stored cooking records
         */
        List<CookingRecord> loadHistory();
    }

    /** Displays history or reports a read failure. */
    interface OutputBoundary {
        /**
         * Displays the completed meals.
         *
         * @param entries the completed meals, newest first
         */
        void showHistory(List<HistoryEntry> entries);

        /**
         * Reports that history could not be loaded.
         *
         * @param message the error to display
         */
        void showHistoryError(String message);
    }

    /**
     * The details displayed for each completed meal.
     *
     * @param cookedOn the date the meal was completed
     * @param recipeName the saved recipe name
     */
    record HistoryEntry(LocalDate cookedOn, String recipeName) {
    }
}

package use_case.complete_meal;

import entity.CookingRecord;
import entity.MealPlan;
import entity.Pantry;

import java.time.LocalDate;

/** Reads and commits the data involved in confirming a planned meal. */
public interface CompleteMealDataAccessInterface {

    /**
     * The plan and pantry used to validate a completion.
     *
     * @param mealPlan the saved plan for the week, or null when none exists
     * @param pantry the fridge inventory before the attempted changes
     */
    record Snapshot(MealPlan mealPlan, Pantry pantry) {
    }

    /**
     * Returns a read-only view of the plan for the requested week and the current pantry.
     * Callers treat the returned entities as snapshots and build replacements for writes.
     *
     * @param weekStart the Monday of the requested week
     * @return the plan and fridge state used for validation
     */
    Snapshot loadSnapshot(LocalDate weekStart);

    /**
     * Saves both updates and appends the history record as one operation.
     * Returns false without saving if the snapshot has changed. An existing history
     * entry for the week and slot raises SlotAlreadyRecordedException. A normal
     * storage failure leaves the original state intact. RecoveryFailedException
     * indicates that a saved change could not be undone.
     *
     * @param original the state that was validated before preparing the updates
     * @param updatedPlan the plan with the selected meal marked as cooked
     * @param updatedPantry the fridge inventory after applying the checklist
     * @param record the history entry for the completed meal
     * @return true if saved, or false if the original state has changed
     */
    boolean saveCompletion(Snapshot original, MealPlan updatedPlan, Pantry updatedPantry,
                           CookingRecord record);

    /** A different meal has already been recorded in the same week and slot. */
    final class SlotAlreadyRecordedException extends IllegalStateException {
    }

    /** The plan or fridge may still contain changes from a failed completion. */
    final class RecoveryFailedException extends IllegalStateException {
        /**
         * Reports that recovery was incomplete.
         *
         * @param cause the original save failure
         */
        public RecoveryFailedException(IllegalStateException cause) {
            super("Could not restore Cooking data after a failed save.", cause);
        }
    }
}

package use_case.add_to_meal_plan;

import entity.MealType;

import java.time.DayOfWeek;

/**
 * The recipe the user is looking at and the slot of the current week to add it to.
 */
public final class AddToMealPlanInputData {
    private final String snapshotHandle;
    private final DayOfWeek day;
    private final MealType mealType;

    /**
     * Creates a request to add a recipe. Validation is performed by the interactor.
     *
     * @param snapshotHandle the handle of the opened recipe's snapshot; may be null
     * @param day the day of the current week; may be null
     * @param mealType the meal of that day; may be null
     */
    public AddToMealPlanInputData(String snapshotHandle, DayOfWeek day, MealType mealType) {
        this.snapshotHandle = snapshotHandle;
        this.day = day;
        this.mealType = mealType;
    }

    /**
     * Returns the handle of the opened recipe's snapshot.
     *
     * @return the handle, or null if none was supplied
     */
    public String getSnapshotHandle() {
        return snapshotHandle;
    }

    /**
     * Returns the chosen day.
     *
     * @return the day, or null if none was chosen
     */
    public DayOfWeek getDay() {
        return day;
    }

    /**
     * Returns the chosen meal.
     *
     * @return the meal, or null if none was chosen
     */
    public MealType getMealType() {
        return mealType;
    }
}

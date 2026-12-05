package interface_adapter.add_to_meal_plan;

import entity.MealType;
import use_case.add_to_meal_plan.AddToMealPlanInputBoundary;
import use_case.add_to_meal_plan.AddToMealPlanInputData;

import java.time.DayOfWeek;
import java.util.Objects;

/**
 * Adapts the details page's "Add to plan" request to the use case.
 */
public final class AddToMealPlanController {
    private final AddToMealPlanInputBoundary interactor;

    /**
     * Creates a controller for the add to meal plan use case.
     *
     * @param interactor the add to meal plan input boundary
     * @throws NullPointerException if interactor is null
     */
    public AddToMealPlanController(AddToMealPlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Asks the use case to add the opened recipe to a slot of the current week.
     *
     * @param snapshotHandle the handle of the opened recipe's snapshot
     * @param day the chosen day
     * @param mealType the chosen meal, e.g. "DINNER", or null if none was chosen
     * @throws IllegalArgumentException if mealType is not a meal type name
     */
    public void execute(String snapshotHandle, DayOfWeek day, String mealType) {
        interactor.execute(new AddToMealPlanInputData(snapshotHandle, day,
                mealType == null ? null : MealType.valueOf(mealType)));
    }
}

package use_case.remove_planned_meal;

import entity.MealPlan;
import entity.MealSlot;
import entity.PlannedMeal;
import use_case.meal_plan.MealPlanWeekOutputData;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Removes the meal in one slot of the week (use case 3b, "Remove").
 * If the saved plans cannot be read or the change cannot be saved, presents an error.
 */
public class RemovePlannedMealInteractor implements RemovePlannedMealInputBoundary {

    static final String NO_MEAL = "There is no meal in that slot.";
    static final String READ_FAILED =
            "Your saved meal plans could not be read, so nothing was removed.";
    static final String SAVE_FAILED = "The meal could not be removed because the change could "
            + "not be saved. Please try again.";

    private final RemovePlannedMealDataAccessInterface dataAccess;
    private final RemovePlannedMealOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess the meal plan data access
     * @param presenter the output boundary
     */
    public RemovePlannedMealInteractor(RemovePlannedMealDataAccessInterface dataAccess,
                                       RemovePlannedMealOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RemovePlannedMealInputData inputData) {
        LocalDate weekStart = inputData.getWeekStart()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        MealSlot slot = new MealSlot(inputData.getDay(), inputData.getMealType());

        MealPlan plan;
        try {
            plan = dataAccess.getMealPlan(weekStart);
        }
        catch (IllegalStateException exception) {
            presenter.prepareFailView(READ_FAILED);
            return;
        }
        PlannedMeal meal = plan == null ? null : plan.getMeals().get(slot);
        if (meal == null) {
            presenter.prepareFailView(NO_MEAL);
            return;
        }

        plan.remove(slot);
        try {
            dataAccess.saveMealPlan(plan);
        }
        catch (IllegalStateException exception) {
            presenter.prepareFailView(SAVE_FAILED);
            return;
        }
        presenter.prepareSuccessView(new RemovePlannedMealOutputData(
                MealPlanWeekOutputData.from(plan), meal.getRecipeName()));
    }
}

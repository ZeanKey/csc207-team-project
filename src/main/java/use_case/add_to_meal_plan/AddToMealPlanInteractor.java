package use_case.add_to_meal_plan;

import entity.MealPlan;
import entity.MealSlot;
import entity.PlannedMeal;
import entity.Recipe;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;
import java.util.Optional;

/**
 * Adds the recipe the user is looking at to a slot of the current week
 * (use case 1c). The meal is planned from the recipe's snapshot, so it holds
 * exactly what the user saw and never changes with the recipe source.
 */
public final class AddToMealPlanInteractor implements AddToMealPlanInputBoundary {
    static final String NO_RECIPE = "Please open a recipe first.";
    static final String NO_SLOT = "Please choose a day and a meal.";
    static final String RECIPE_GONE = "This recipe is no longer open. Please open it again.";
    static final String SLOT_TAKEN = "That slot already has a meal. Pick another slot, "
            + "or remove that meal on the Meal Plan page first.";
    static final String READ_FAILED =
            "Your saved meal plans could not be read, so the recipe was not added.";
    static final String SAVE_FAILED = "The recipe could not be added because the change "
            + "could not be saved. Please try again.";

    private final AddToMealPlanRecipeDataAccessInterface recipes;
    private final AddToMealPlanDataAccessInterface mealPlans;
    private final AddToMealPlanOutputBoundary presenter;
    private final Clock clock;

    /**
     * Creates an add to meal plan interactor.
     *
     * @param recipes gives back the opened recipe by its snapshot handle
     * @param mealPlans reads and saves meal plans
     * @param presenter the output boundary receiving the result
     * @param clock decides which week is the current one
     * @throws NullPointerException if any argument is null
     */
    public AddToMealPlanInteractor(AddToMealPlanRecipeDataAccessInterface recipes,
                                   AddToMealPlanDataAccessInterface mealPlans,
                                   AddToMealPlanOutputBoundary presenter, Clock clock) {
        this.recipes = Objects.requireNonNull(recipes);
        this.mealPlans = Objects.requireNonNull(mealPlans);
        this.presenter = Objects.requireNonNull(presenter);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Adds the recipe to the chosen slot of the current week, or presents why not.
     *
     * @param inputData the recipe and the slot, or null for an invalid request
     */
    @Override
    public void execute(AddToMealPlanInputData inputData) {
        if (inputData == null || inputData.getSnapshotHandle() == null
                || inputData.getSnapshotHandle().isBlank()) {
            presenter.prepareFailView(NO_RECIPE);
            return;
        }
        if (inputData.getDay() == null || inputData.getMealType() == null) {
            presenter.prepareFailView(NO_SLOT);
            return;
        }
        final Optional<Recipe> recipe = recipes.findSnapshot(inputData.getSnapshotHandle());
        if (recipe.isEmpty()) {
            presenter.prepareFailView(RECIPE_GONE);
            return;
        }
        final LocalDate weekStart = LocalDate.now(clock)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        final MealPlan saved;
        try {
            saved = mealPlans.getMealPlan(weekStart);
        }
        catch (IllegalStateException exception) {
            presenter.prepareFailView(READ_FAILED);
            return;
        }
        final MealPlan plan = saved == null ? new MealPlan(weekStart) : saved;
        final MealSlot slot = new MealSlot(inputData.getDay(), inputData.getMealType());
        if (plan.getMeals().containsKey(slot)) {
            presenter.prepareFailView(SLOT_TAKEN);
            return;
        }
        plan.assign(slot, PlannedMeal.fromRecipe(recipe.get()));
        try {
            mealPlans.saveMealPlan(plan);
        }
        catch (IllegalStateException exception) {
            presenter.prepareFailView(SAVE_FAILED);
            return;
        }
        presenter.prepareSuccessView(new AddToMealPlanOutputData(recipe.get().getName(),
                inputData.getDay(), inputData.getMealType().name()));
    }
}

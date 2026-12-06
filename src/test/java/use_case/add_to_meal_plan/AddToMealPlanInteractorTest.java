package use_case.add_to_meal_plan;

import entity.IngredientName;
import entity.MealPlan;
import entity.MealSlot;
import entity.MealType;
import entity.PlannedMeal;
import entity.Recipe;
import entity.RecipeIngredient;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddToMealPlanInteractorTest {
    /** A Wednesday, so the current week starts on Monday 2026-11-30. */
    private static final Clock WEDNESDAY = Clock.fixed(
            LocalDate.of(2026, 12, 2).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 30);
    private static final Recipe SOUP = new Recipe("meal:1", "Soup", "Starter", "French", "Boil.",
            URI.create("https://example.com/soup.jpg"),
            List.of(new RecipeIngredient(IngredientName.fromRawName("Onion"), "2")));

    private final FakeSnapshots snapshots = new FakeSnapshots();
    private final FakeMealPlans mealPlans = new FakeMealPlans();
    private final FakePresenter presenter = new FakePresenter();
    private final AddToMealPlanInteractor interactor =
            new AddToMealPlanInteractor(snapshots, mealPlans, presenter, WEDNESDAY);

    @Test
    void recipeIsAddedToANewPlanForTheCurrentWeek() {
        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.FRIDAY, MealType.DINNER));

        final MealPlan saved = mealPlans.plans.get(MONDAY);
        final PlannedMeal meal = saved.getMeals().get(new MealSlot(DayOfWeek.FRIDAY, MealType.DINNER));
        assertEquals(PlannedMeal.fromRecipe(SOUP), meal);
        assertEquals("Boil.", meal.getInstructions());
        assertEquals(1, mealPlans.saveCount);
        assertEquals("Soup", presenter.success.getRecipeName());
        assertEquals(DayOfWeek.FRIDAY, presenter.success.getDay());
        assertEquals("DINNER", presenter.success.getMealType());
        assertNull(presenter.failure);
    }

    @Test
    void recipeIsAddedNextToMealsAlreadyPlanned() {
        final MealPlan plan = new MealPlan(MONDAY);
        final PlannedMeal bread = new PlannedMeal("meal:2", "Bread", List.of());
        plan.assign(new MealSlot(DayOfWeek.MONDAY, MealType.LUNCH), bread);
        mealPlans.plans.put(MONDAY, plan);

        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.MONDAY, MealType.DINNER));

        final MealPlan saved = mealPlans.plans.get(MONDAY);
        assertEquals(2, saved.getMeals().size());
        assertSame(bread, saved.getMeals().get(new MealSlot(DayOfWeek.MONDAY, MealType.LUNCH)));
        assertEquals("Soup", presenter.success.getRecipeName());
    }

    @Test
    void takenSlotIsRejectedAndNothingIsSaved() {
        final MealPlan plan = new MealPlan(MONDAY);
        plan.assign(new MealSlot(DayOfWeek.MONDAY, MealType.DINNER),
                new PlannedMeal("meal:2", "Bread", List.of()));
        mealPlans.plans.put(MONDAY, plan);

        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.MONDAY, MealType.DINNER));

        assertEquals(AddToMealPlanInteractor.SLOT_TAKEN, presenter.failure);
        assertEquals("Bread", plan.getMeals().get(new MealSlot(DayOfWeek.MONDAY, MealType.DINNER))
                .getRecipeName());
        assertEquals(0, mealPlans.saveCount);
    }

    @Test
    void missingRecipeIsRejected() {
        for (AddToMealPlanInputData input : new AddToMealPlanInputData[] {
                null,
                new AddToMealPlanInputData(null, DayOfWeek.MONDAY, MealType.DINNER),
                new AddToMealPlanInputData(" ", DayOfWeek.MONDAY, MealType.DINNER)}) {
            presenter.failure = null;
            interactor.execute(input);
            assertEquals(AddToMealPlanInteractor.NO_RECIPE, presenter.failure);
        }
        assertEquals(0, mealPlans.readCount);
    }

    @Test
    void missingSlotIsRejected() {
        interactor.execute(new AddToMealPlanInputData("handle-1", null, MealType.DINNER));
        assertEquals(AddToMealPlanInteractor.NO_SLOT, presenter.failure);

        presenter.failure = null;
        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.MONDAY, null));
        assertEquals(AddToMealPlanInteractor.NO_SLOT, presenter.failure);
        assertEquals(0, mealPlans.readCount);
    }

    @Test
    void unknownSnapshotIsReportedInsteadOfLoadingTheRecipeAgain() {
        interactor.execute(new AddToMealPlanInputData("expired", DayOfWeek.MONDAY, MealType.DINNER));

        assertEquals(AddToMealPlanInteractor.RECIPE_GONE, presenter.failure);
        assertEquals(0, mealPlans.readCount);
    }

    @Test
    void storageFailuresAreReported() {
        mealPlans.failReads = true;
        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.MONDAY, MealType.DINNER));
        assertEquals(AddToMealPlanInteractor.READ_FAILED, presenter.failure);

        mealPlans.failReads = false;
        mealPlans.failSaves = true;
        presenter.failure = null;
        interactor.execute(new AddToMealPlanInputData("handle-1", DayOfWeek.MONDAY, MealType.DINNER));
        assertEquals(AddToMealPlanInteractor.SAVE_FAILED, presenter.failure);
        assertNull(presenter.success);
        assertFalse(mealPlans.plans.containsKey(MONDAY));
    }

    @Test
    void missingDependenciesAreRejected() {
        assertThrows(NullPointerException.class,
                () -> new AddToMealPlanInteractor(null, mealPlans, presenter, WEDNESDAY));
        assertThrows(NullPointerException.class,
                () -> new AddToMealPlanInteractor(snapshots, null, presenter, WEDNESDAY));
        assertThrows(NullPointerException.class,
                () -> new AddToMealPlanInteractor(snapshots, mealPlans, null, WEDNESDAY));
        assertThrows(NullPointerException.class,
                () -> new AddToMealPlanInteractor(snapshots, mealPlans, presenter, null));
        assertTrue(snapshots.findSnapshot("handle-1").isPresent());
    }

    private static final class FakeSnapshots implements AddToMealPlanRecipeDataAccessInterface {
        @Override
        public Optional<Recipe> findSnapshot(String snapshotHandle) {
            return "handle-1".equals(snapshotHandle) ? Optional.of(SOUP) : Optional.empty();
        }
    }

    private static final class FakeMealPlans implements AddToMealPlanDataAccessInterface {
        private final Map<LocalDate, MealPlan> plans = new HashMap<>();
        private boolean failReads;
        private boolean failSaves;
        private int readCount;
        private int saveCount;

        @Override
        public MealPlan getMealPlan(LocalDate weekStart) {
            readCount++;
            if (failReads) {
                throw new IllegalStateException("bad file");
            }
            return plans.get(weekStart);
        }

        @Override
        public void saveMealPlan(MealPlan mealPlan) {
            if (failSaves) {
                throw new IllegalStateException("disk full");
            }
            saveCount++;
            plans.put(mealPlan.getWeekStart(), mealPlan);
        }
    }

    private static final class FakePresenter implements AddToMealPlanOutputBoundary {
        private AddToMealPlanOutputData success;
        private String failure;

        @Override
        public void prepareSuccessView(AddToMealPlanOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}

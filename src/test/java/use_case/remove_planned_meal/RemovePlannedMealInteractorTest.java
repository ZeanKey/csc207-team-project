package use_case.remove_planned_meal;

import data_access.InMemoryMealPlanDataAccessObject;
import entity.MealPlan;
import entity.MealSlot;
import entity.MealType;
import entity.PlannedMeal;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RemovePlannedMealInteractorTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private static final MealSlot TUESDAY_DINNER = new MealSlot(DayOfWeek.TUESDAY, MealType.DINNER);

    private static class CapturingPresenter implements RemovePlannedMealOutputBoundary {
        RemovePlannedMealOutputData success;
        String error;

        @Override
        public void prepareSuccessView(RemovePlannedMealOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    /**
     * Wraps a working data access object and can make reading or saving fail,
     * like a damaged or read-only mealplans.json.
     */
    private static class FailingDataAccess implements RemovePlannedMealDataAccessInterface {
        private final InMemoryMealPlanDataAccessObject saved = daoWithPasta();
        private final boolean readFails;

        FailingDataAccess(boolean readFails) {
            this.readFails = readFails;
        }

        @Override
        public MealPlan getMealPlan(LocalDate weekStart) {
            if (readFails) {
                throw new IllegalStateException("Could not read meal plan file");
            }
            return saved.getMealPlan(weekStart);
        }

        @Override
        public void saveMealPlan(MealPlan mealPlan) {
            throw new IllegalStateException("Could not write meal plan file");
        }
    }

    private static InMemoryMealPlanDataAccessObject daoWithPasta() {
        InMemoryMealPlanDataAccessObject dao = new InMemoryMealPlanDataAccessObject();
        MealPlan plan = new MealPlan(MONDAY);
        plan.assign(TUESDAY_DINNER, new PlannedMeal("1", "Pasta", List.of()));
        dao.saveMealPlan(plan);
        return dao;
    }

    @Test
    void removesMealAndSaves() {
        InMemoryMealPlanDataAccessObject dao = daoWithPasta();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(dao, presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.TUESDAY, MealType.DINNER));

        assertNull(presenter.error);
        assertEquals("Pasta", presenter.success.getRemovedRecipeName());
        assertTrue(presenter.success.getWeek().isEmpty());
        assertTrue(dao.getMealPlan(MONDAY).getMeals().isEmpty());
    }

    @Test
    void cookedMealCanStillBeRemoved() {
        InMemoryMealPlanDataAccessObject dao = daoWithPasta();
        dao.getMealPlan(MONDAY).getMeals().get(TUESDAY_DINNER).markCooked();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(dao, presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.TUESDAY, MealType.DINNER));

        assertNull(presenter.error);
        assertTrue(dao.getMealPlan(MONDAY).getMeals().isEmpty());
    }

    @Test
    void anyDayOfTheWeekFindsThatWeek() {
        InMemoryMealPlanDataAccessObject dao = daoWithPasta();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(dao, presenter).execute(
                new RemovePlannedMealInputData(MONDAY.plusDays(4), DayOfWeek.TUESDAY, MealType.DINNER));

        assertNull(presenter.error);
        assertTrue(dao.getMealPlan(MONDAY).getMeals().isEmpty());
    }

    @Test
    void failsWhenSlotIsEmpty() {
        InMemoryMealPlanDataAccessObject dao = daoWithPasta();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(dao, presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.MONDAY, MealType.LUNCH));

        assertEquals(RemovePlannedMealInteractor.NO_MEAL, presenter.error);
        assertNull(presenter.success);
        assertEquals(1, dao.getMealPlan(MONDAY).getMeals().size());
    }

    @Test
    void failsWhenNothingIsSavedForTheWeek() {
        InMemoryMealPlanDataAccessObject dao = new InMemoryMealPlanDataAccessObject();
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(dao, presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.TUESDAY, MealType.DINNER));

        assertEquals(RemovePlannedMealInteractor.NO_MEAL, presenter.error);
        assertNull(dao.getMealPlan(MONDAY));
    }

    @Test
    void showsErrorWhenSavedPlansCannotBeRead() {
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(new FailingDataAccess(true), presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.TUESDAY, MealType.DINNER));

        assertEquals(RemovePlannedMealInteractor.READ_FAILED, presenter.error);
        assertNull(presenter.success);
    }

    @Test
    void showsErrorWhenChangeCannotBeSaved() {
        CapturingPresenter presenter = new CapturingPresenter();

        new RemovePlannedMealInteractor(new FailingDataAccess(false), presenter).execute(
                new RemovePlannedMealInputData(MONDAY, DayOfWeek.TUESDAY, MealType.DINNER));

        assertEquals(RemovePlannedMealInteractor.SAVE_FAILED, presenter.error);
        assertNull(presenter.success);
    }
}

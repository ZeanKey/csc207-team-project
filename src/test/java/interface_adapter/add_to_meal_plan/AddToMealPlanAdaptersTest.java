package interface_adapter.add_to_meal_plan;

import entity.MealType;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import org.junit.jupiter.api.Test;
import use_case.add_to_meal_plan.AddToMealPlanInputData;
import use_case.add_to_meal_plan.AddToMealPlanOutputData;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AddToMealPlanAdaptersTest {
    private final RecipeDetailViewModel viewModel = new RecipeDetailViewModel();
    private final AddToMealPlanPresenter presenter = new AddToMealPlanPresenter(viewModel);
    private final AtomicInteger notifications = new AtomicInteger();

    AddToMealPlanAdaptersTest() {
        final RecipeDetailState state = new RecipeDetailState();
        state.setName("Soup");
        state.setSnapshotHandle("handle-1");
        viewModel.setState(state);
        viewModel.addListener(notifications::incrementAndGet);
    }

    @Test
    void successConfirmsTheSlotAndKeepsTheRecipe() {
        presenter.prepareSuccessView(new AddToMealPlanOutputData("Soup", DayOfWeek.MONDAY, "DINNER"));

        assertEquals("Added Soup to Monday dinner.", viewModel.getState().getMessage());
        assertEquals("Soup", viewModel.getState().getName());
        assertEquals("handle-1", viewModel.getState().getSnapshotHandle());
        assertEquals(1, notifications.get());
    }

    @Test
    void failureShowsTheMessageAndKeepsTheRecipe() {
        presenter.prepareFailView("That slot already has a meal.");

        assertEquals("That slot already has a meal.", viewModel.getState().getMessage());
        assertEquals("Soup", viewModel.getState().getName());
        assertEquals(1, notifications.get());
    }

    @Test
    void controllerPassesTheChosenSlot() {
        final List<AddToMealPlanInputData> requests = new ArrayList<>();
        final AddToMealPlanController controller = new AddToMealPlanController(requests::add);

        controller.execute("handle-1", DayOfWeek.FRIDAY, "LUNCH");
        controller.execute("handle-1", DayOfWeek.FRIDAY, null);

        assertEquals("handle-1", requests.get(0).getSnapshotHandle());
        assertEquals(DayOfWeek.FRIDAY, requests.get(0).getDay());
        assertEquals(MealType.LUNCH, requests.get(0).getMealType());
        assertNull(requests.get(1).getMealType());
        assertThrows(NullPointerException.class, () -> new AddToMealPlanController(null));
        assertThrows(NullPointerException.class, () -> new AddToMealPlanPresenter(null));
    }
}

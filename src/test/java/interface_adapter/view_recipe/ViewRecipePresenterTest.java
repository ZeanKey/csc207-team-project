package interface_adapter.view_recipe;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import org.junit.jupiter.api.Test;
import use_case.view_recipe.RecipeIngredientOutputData;
import use_case.view_recipe.ViewRecipeInputBoundary;
import use_case.view_recipe.ViewRecipeInputData;
import use_case.view_recipe.ViewRecipeOutputData;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewRecipePresenterTest {
    private final RecipeDetailViewModel viewModel = new RecipeDetailViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final List<String> errors = new ArrayList<>();
    private final ViewRecipePresenter presenter =
            new ViewRecipePresenter(viewModel, viewManagerModel, "saved recipes", errors::add);
    private final AtomicInteger notifications = new AtomicInteger();
    private final List<Object> pageSwitches = new ArrayList<>();

    ViewRecipePresenterTest() {
        viewManagerModel.setState("saved recipes");
        viewModel.addListener(notifications::incrementAndGet);
        viewManagerModel.addPropertyChangeListener(event -> pageSwitches.add(event.getNewValue()));
    }

    @Test
    void resultIsDroppedWhenTheUserHasLeftTheOpeningPage() {
        final RecipeDetailState shown = viewModel.getState();
        viewManagerModel.setState("fridge");

        presenter.prepareSuccessView(new ViewRecipeOutputData("handle-1", "Soup", null, null,
                null, null, List.of()));

        assertEquals("fridge", viewManagerModel.getState());
        assertTrue(pageSwitches.isEmpty());
        assertEquals(0, notifications.get());
        assertSame(shown, viewModel.getState());
    }

    @Test
    void successShowsEveryDetail() {
        presenter.prepareSuccessView(new ViewRecipeOutputData("handle-1", "Soup", "Starter", "French",
                "Boil.", URI.create("https://img/soup.jpg"),
                List.of(new RecipeIngredientOutputData("Onion", "2"))));

        final RecipeDetailState state = viewModel.getState();
        assertEquals("handle-1", state.getSnapshotHandle());
        assertEquals("Soup", state.getName());
        assertEquals("Starter", state.getCategory());
        assertEquals("French", state.getArea());
        assertEquals("Boil.", state.getInstructions());
        assertEquals("https://img/soup.jpg", state.getThumbnailUrl());
        assertEquals(1, state.getIngredients().size());
        assertEquals("Onion", state.getIngredients().get(0).getName());
        assertEquals("2", state.getIngredients().get(0).getMeasure());
        assertEquals("", state.getMessage());
        assertEquals("saved recipes", state.getReturnViewName());
        assertEquals(1, notifications.get());
        assertEquals(RecipeDetailViewModel.VIEW_NAME, viewManagerModel.getState());
        assertEquals(List.of(RecipeDetailViewModel.VIEW_NAME), pageSwitches);
    }

    @Test
    void missingDetailsBecomeEmptyText() {
        presenter.prepareSuccessView(new ViewRecipeOutputData("handle-2", "Bread", null, null,
                null, null, List.of(new RecipeIngredientOutputData("Flour", null))));

        final RecipeDetailState state = viewModel.getState();
        assertEquals("", state.getCategory());
        assertEquals("", state.getArea());
        assertEquals("", state.getInstructions());
        assertEquals("", state.getThumbnailUrl());
        assertEquals("", state.getIngredients().get(0).getMeasure());
    }

    @Test
    void failureGoesToTheOpeningPageAndDoesNotSwitch() {
        viewManagerModel.setState("saved recipes");

        presenter.prepareFailView("Please try again.");

        assertEquals(List.of("Please try again."), errors);
        assertEquals(0, notifications.get());
        assertEquals("saved recipes", viewManagerModel.getState());
        assertTrue(pageSwitches.isEmpty());
    }

    @Test
    void stateWithoutReturnPageHasEmptyName() {
        final RecipeDetailState state = new RecipeDetailState();
        assertEquals("", state.getReturnViewName());
        state.setReturnViewName(null);
        assertEquals("", state.getReturnViewName());
    }

    @Test
    void controllerPassesTheChosenIdToTheUseCase() {
        final List<String> requested = new ArrayList<>();
        final ViewRecipeInputBoundary interactor =
                (ViewRecipeInputData input) -> requested.add(input.getRecipeId());

        new ViewRecipeController(interactor).execute("meal:1");

        assertEquals(List.of("meal:1"), requested);
    }
}

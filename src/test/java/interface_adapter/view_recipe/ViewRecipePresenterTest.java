package interface_adapter.view_recipe;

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
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewRecipePresenterTest {
    private final RecipeDetailViewModel viewModel = new RecipeDetailViewModel();
    private final ViewRecipePresenter presenter = new ViewRecipePresenter(viewModel);
    private final AtomicInteger notifications = new AtomicInteger();

    ViewRecipePresenterTest() {
        viewModel.addListener(notifications::incrementAndGet);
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
        assertEquals(1, notifications.get());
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
    void failureClearsPreviousRecipeAndShowsError() {
        presenter.prepareSuccessView(new ViewRecipeOutputData("handle-1", "Soup", null, null,
                null, null, List.of()));

        presenter.prepareFailView("Please try again.");

        final RecipeDetailState state = viewModel.getState();
        assertEquals("", state.getSnapshotHandle());
        assertEquals("", state.getName());
        assertTrue(state.getIngredients().isEmpty());
        assertEquals("Please try again.", state.getMessage());
        assertEquals(2, notifications.get());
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

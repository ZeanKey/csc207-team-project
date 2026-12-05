package interface_adapter.search_recipes;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchRecipesOpenErrorTargetTest {

    @Test
    void errorIsShownUnderTheKeptResults() {
        final SearchRecipesViewModel viewModel = new SearchRecipesViewModel();
        final SearchRecipesState results = new SearchRecipesState();
        results.setResults(List.of(new RecipeSearchResultViewData("meal:1", "Soup", "")));
        viewModel.setState(results);
        final AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(notifications::incrementAndGet);

        new SearchRecipesOpenErrorTarget(viewModel).showOpenError("Please try again.");

        final SearchRecipesState state = viewModel.getState();
        assertEquals(1, state.getResults().size());
        assertEquals("Soup", state.getResults().get(0).getName());
        assertEquals("Please try again.", state.getMessage());
        assertEquals(1, notifications.get());
    }
}

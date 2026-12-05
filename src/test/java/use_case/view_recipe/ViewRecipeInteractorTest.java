package use_case.view_recipe;

import entity.IngredientName;
import entity.Recipe;
import entity.RecipeIngredient;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewRecipeInteractorTest {
    private static final URI PICTURE = URI.create("https://example.com/soup.jpg");
    private static final Recipe SOUP = new Recipe("meal:1", "Soup", "Starter", "French",
            "Boil.", PICTURE, List.of(
                    new RecipeIngredient(IngredientName.fromRawName("Onion"), "2"),
                    new RecipeIngredient(IngredientName.fromRawName("Salt"), null)));

    private final FakeRecipes recipes = new FakeRecipes();
    private final FakeSnapshots snapshots = new FakeSnapshots();
    private final FakePresenter presenter = new FakePresenter();
    private final ViewRecipeInteractor interactor =
            new ViewRecipeInteractor(recipes, snapshots, presenter);

    @Test
    void loadedRecipeIsStoredAndPresented() {
        recipes.result = Optional.of(SOUP);

        interactor.execute(new ViewRecipeInputData("meal:1"));

        assertEquals("meal:1", recipes.requestedId);
        assertSame(SOUP, snapshots.saved);
        final ViewRecipeOutputData output = presenter.success;
        assertEquals("handle-1", output.getSnapshotHandle());
        assertEquals("Soup", output.getName());
        assertEquals("Starter", output.getCategory());
        assertEquals("French", output.getArea());
        assertEquals("Boil.", output.getInstructions());
        assertEquals(PICTURE, output.getThumbnail());
        assertEquals(2, output.getIngredients().size());
        assertEquals("Onion", output.getIngredients().get(0).getName());
        assertEquals("2", output.getIngredients().get(0).getMeasure());
        assertEquals("Salt", output.getIngredients().get(1).getName());
        assertEquals("", output.getIngredients().get(1).getMeasure());
        assertNull(presenter.failure);
    }

    @Test
    void recipeWithoutOptionalDetailsIsPresented() {
        recipes.result = Optional.of(new Recipe("meal:2", "Bread", null, null, null, null, List.of()));

        interactor.execute(new ViewRecipeInputData("meal:2"));

        final ViewRecipeOutputData output = presenter.success;
        assertNull(output.getCategory());
        assertNull(output.getArea());
        assertNull(output.getInstructions());
        assertNull(output.getThumbnail());
        assertTrue(output.getIngredients().isEmpty());
    }

    @Test
    void missingIdIsRejectedWithoutLoading() {
        for (ViewRecipeInputData input : new ViewRecipeInputData[] {
                null, new ViewRecipeInputData(null), new ViewRecipeInputData("  ")}) {
            presenter.failure = null;
            interactor.execute(input);
            assertEquals(ViewRecipeInteractor.NO_RECIPE_MESSAGE, presenter.failure);
        }
        assertNull(recipes.requestedId);
        assertNull(snapshots.saved);
        assertNull(presenter.success);
    }

    @Test
    void unknownRecipeIsReportedAndNothingIsStored() {
        recipes.result = Optional.empty();

        interactor.execute(new ViewRecipeInputData("meal:404"));

        assertEquals(ViewRecipeInteractor.NOT_FOUND_MESSAGE, presenter.failure);
        assertNull(snapshots.saved);
        assertNull(presenter.success);
    }

    @Test
    void dataAccessFailureIsReported() {
        recipes.failure = new IOException("offline");

        interactor.execute(new ViewRecipeInputData("meal:1"));

        assertEquals(ViewRecipeInteractor.LOAD_FAILED_MESSAGE, presenter.failure);
        assertNull(snapshots.saved);
    }

    @Test
    void outputIngredientsCannotBeChanged() {
        final List<RecipeIngredientOutputData> lines = new ArrayList<>();
        lines.add(new RecipeIngredientOutputData("Onion", "2"));
        final ViewRecipeOutputData output =
                new ViewRecipeOutputData("h", "Soup", null, null, null, null, lines);
        lines.clear();

        assertEquals(1, output.getIngredients().size());
        assertThrows(UnsupportedOperationException.class, () -> output.getIngredients().clear());
    }

    @Test
    void missingDependenciesAreRejected() {
        assertThrows(NullPointerException.class, () -> new ViewRecipeInteractor(null, snapshots, presenter));
        assertThrows(NullPointerException.class, () -> new ViewRecipeInteractor(recipes, null, presenter));
        assertThrows(NullPointerException.class, () -> new ViewRecipeInteractor(recipes, snapshots, null));
    }

    private static final class FakeRecipes implements ViewRecipeDataAccessInterface {
        private Optional<Recipe> result = Optional.empty();
        private IOException failure;
        private String requestedId;

        @Override
        public Optional<Recipe> findById(String recipeId) throws IOException {
            requestedId = recipeId;
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }

    private static final class FakeSnapshots implements RecipeSnapshotDataAccessInterface {
        private Recipe saved;

        @Override
        public String save(Recipe recipe) {
            saved = recipe;
            return "handle-1";
        }
    }

    private static final class FakePresenter implements ViewRecipeOutputBoundary {
        private ViewRecipeOutputData success;
        private String failure;

        @Override
        public void prepareSuccessView(ViewRecipeOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}

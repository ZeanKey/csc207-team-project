package view;

import data_access.InMemoryRecipeSnapshotDataAccessObject;
import entity.Recipe;
import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesOpenErrorTarget;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.view_recipe.ViewRecipeController;
import interface_adapter.view_recipe.ViewRecipePresenter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.search_recipes.RecipeSearchResult;
import use_case.search_recipes.RecipeSearchType;
import use_case.search_recipes.SearchRecipesDataAccessInterface;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.view_recipe.ViewRecipeDataAccessInterface;
import use_case.view_recipe.ViewRecipeInteractor;
import use_case.view_recipe.ViewRecipeOutputBoundary;
import use_case.view_recipe.ViewRecipeOutputData;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Opens a recipe whose lookup is slow, through the real views and page
 * switching, to check what happens when the user stays or leaves meanwhile.
 */
class RecipeOpenNavigationTest {
    private static final String RECIPES = SearchRecipesViewModel.VIEW_NAME;
    private static final String DETAILS = RecipeDetailViewModel.VIEW_NAME;
    private static final String FRIDGE = "fridge";

    private final CountDownLatch lookupStarted = new CountDownLatch(1);
    private final CountDownLatch releaseLookup = new CountDownLatch(1);
    private final CountDownLatch presented = new CountDownLatch(1);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final RecipeDetailViewModel detailViewModel = new RecipeDetailViewModel();
    private final JPanel fridgePage = new JPanel();
    private RecipeSearchView searchView;
    private RecipeDetailView detailView;

    @BeforeEach
    void buildPages() throws Exception {
        final SearchRecipesDataAccessInterface searches = new SearchRecipesDataAccessInterface() {
            @Override
            public List<RecipeSearchResult> searchByName(String keyword) {
                return List.of(new RecipeSearchResult("meal:1", "Soup", null));
            }

            @Override
            public List<RecipeSearchResult> searchByIngredient(String keyword) {
                return List.of();
            }
        };
        final ViewRecipeDataAccessInterface slowLookup = recipeId -> {
            lookupStarted.countDown();
            try {
                releaseLookup.await(5, TimeUnit.SECONDS);
            }
            catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            return Optional.of(new Recipe(recipeId, "Soup", null, null, "Boil.", null, List.of()));
        };
        final SearchRecipesViewModel searchViewModel = new SearchRecipesViewModel();
        final ViewRecipePresenter presenter = new ViewRecipePresenter(detailViewModel,
                viewManagerModel, RECIPES, new SearchRecipesOpenErrorTarget(searchViewModel));
        final ViewRecipeOutputBoundary signallingPresenter = new ViewRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(ViewRecipeOutputData outputData) {
                presenter.prepareSuccessView(outputData);
                presented.countDown();
            }

            @Override
            public void prepareFailView(String message) {
                presenter.prepareFailView(message);
                presented.countDown();
            }
        };

        SwingUtilities.invokeAndWait(() -> {
            final CardLayout cards = new CardLayout();
            final JPanel cardPanel = new JPanel(cards);
            final ViewManager viewManager = new ViewManager(cardPanel, cards, viewManagerModel);
            searchView = new RecipeSearchView(searchViewModel);
            detailView = new RecipeDetailView(detailViewModel, viewManagerModel);
            searchView.setSearchRecipesController(new SearchRecipesController(
                    new SearchRecipesInteractor(searches, new SearchRecipesPresenter(searchViewModel))));
            searchView.setViewRecipeController(new ViewRecipeController(new ViewRecipeInteractor(
                    slowLookup, new InMemoryRecipeSnapshotDataAccessObject(), signallingPresenter)));
            viewManager.addView(RECIPES, searchView, () -> { });
            viewManager.addView(DETAILS, detailView, () -> { });
            viewManager.addView(FRIDGE, fridgePage, () -> { });
            viewManagerModel.setState(RECIPES);
            viewManagerModel.firePropertyChanged();
        });
        new SearchRecipesController(new SearchRecipesInteractor(searches,
                new SearchRecipesPresenter(searchViewModel))).execute("soup", RecipeSearchType.NAME);
        SwingUtilities.invokeAndWait(() -> { });
    }

    @Test
    void recipeOpensWhenTheUserStaysOnRecipes() throws Exception {
        openSoupAndWaitForLookup();

        releaseLookup.countDown();
        waitForResult();

        assertEquals(DETAILS, viewManagerModel.getState());
        assertTrue(detailView.isVisible());
        assertEquals("Soup", detailViewModel.getState().getName());
        assertEquals(RECIPES, detailViewModel.getState().getReturnViewName());
    }

    @Test
    void lateResultDoesNotPullTheUserBackFromAnotherPage() throws Exception {
        openSoupAndWaitForLookup();
        SwingUtilities.invokeAndWait(() -> {
            viewManagerModel.setState(FRIDGE);
            viewManagerModel.firePropertyChanged();
        });

        releaseLookup.countDown();
        waitForResult();

        assertEquals(FRIDGE, viewManagerModel.getState());
        assertTrue(fridgePage.isVisible());
        assertFalse(detailView.isVisible());
        assertEquals("", detailViewModel.getState().getName());
    }

    private void openSoupAndWaitForLookup() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final JButton soup = findButton(searchView, "Soup");
            assertNotNull(soup);
            soup.doClick(0);
        });
        assertTrue(lookupStarted.await(5, TimeUnit.SECONDS));
    }

    private void waitForResult() throws Exception {
        assertTrue(presented.await(5, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static JButton findButton(Container container, String accessibleName) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton button
                    && accessibleName.equals(button.getAccessibleContext().getAccessibleName())) {
                return button;
            }
            if (component instanceof Container child) {
                final JButton found = findButton(child, accessibleName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}

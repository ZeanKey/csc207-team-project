package app;

import data_access.InMemoryRecipeSnapshotDataAccessObject;
import data_access.MealDbRecipeDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesOpenErrorTarget;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.view_recipe.ViewRecipeController;
import interface_adapter.view_recipe.ViewRecipePresenter;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.view_recipe.ViewRecipeInteractor;
import view.RecipeDetailView;
import view.RecipeSearchView;
import view.ViewManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.CardLayout;

/**
 * Standalone entry point for the Recipes and recipe details pages, without
 * the rest of the app.
 */
public final class RecipeSearchDemo {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;

    private RecipeSearchDemo() { }

    /**
     * Starts the standalone Recipes window.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final MealDbRecipeDataAccessObject recipes = new MealDbRecipeDataAccessObject();
            final InMemoryRecipeSnapshotDataAccessObject snapshots =
                    new InMemoryRecipeSnapshotDataAccessObject();
            final CardLayout cardLayout = new CardLayout();
            final JPanel cardPanel = new JPanel(cardLayout);
            final ViewManagerModel viewManagerModel = new ViewManagerModel();
            final ViewManager viewManager =
                    new ViewManager(cardPanel, cardLayout, viewManagerModel);

            final SearchRecipesViewModel searchViewModel = new SearchRecipesViewModel();
            final RecipeDetailViewModel detailViewModel = new RecipeDetailViewModel();
            final RecipeSearchView searchView = new RecipeSearchView(searchViewModel);
            searchView.setSearchRecipesController(new SearchRecipesController(
                    new SearchRecipesInteractor(recipes,
                            new SearchRecipesPresenter(searchViewModel))));
            searchView.setViewRecipeController(new ViewRecipeController(
                    new ViewRecipeInteractor(recipes, snapshots, new ViewRecipePresenter(
                            detailViewModel, viewManagerModel, SearchRecipesViewModel.VIEW_NAME,
                            new SearchRecipesOpenErrorTarget(searchViewModel)))));
            viewManager.addView(SearchRecipesViewModel.VIEW_NAME, searchView, () -> { });
            viewManager.addView(RecipeDetailViewModel.VIEW_NAME,
                    new RecipeDetailView(detailViewModel, viewManagerModel), () -> { });

            final JFrame frame = new JFrame("MealMate — Recipes");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(cardPanel);
            frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

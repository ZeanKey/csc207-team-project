package app;

import data_access.InMemoryRecipeSnapshotDataAccessObject;
import data_access.MealDbRecipeDataAccessObject;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.view_recipe.ViewRecipeController;
import interface_adapter.view_recipe.ViewRecipePresenter;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.view_recipe.ViewRecipeInteractor;
import view.RecipeDetailView;
import view.RecipeSearchView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Standalone entry point until the team's use cases are assembled together.
 */
public final class RecipeSearchDemo {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;

    private RecipeSearchDemo() { }

    /**
     * Starts the standalone search window.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final MealDbRecipeDataAccessObject recipes = new MealDbRecipeDataAccessObject();
            final InMemoryRecipeSnapshotDataAccessObject snapshots =
                    new InMemoryRecipeSnapshotDataAccessObject();
            final SearchRecipesViewModel viewModel = new SearchRecipesViewModel();
            final RecipeDetailViewModel detailViewModel = new RecipeDetailViewModel();
            final RecipeSearchView view = new RecipeSearchView(viewModel,
                    new RecipeDetailView(detailViewModel));
            view.setSearchRecipesController(new SearchRecipesController(
                    new SearchRecipesInteractor(recipes, new SearchRecipesPresenter(viewModel))));
            view.setViewRecipeController(new ViewRecipeController(
                    new ViewRecipeInteractor(recipes, snapshots,
                            new ViewRecipePresenter(detailViewModel))));
            final JFrame frame = new JFrame("MealMate — Recipes");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

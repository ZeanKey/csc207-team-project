package app;

import data_access.FileCookingLogDataAccessObject;
import data_access.FileMealPlanDataAccessObject;
import data_access.FilePantryDataAccessObject;
import data_access.FileShoppingListDataAccessObject;
import data_access.InMemoryRecipeSnapshotDataAccessObject;
import data_access.MealDbRecipeDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_to_meal_plan.AddToMealPlanController;
import interface_adapter.add_to_meal_plan.AddToMealPlanPresenter;
import interface_adapter.add_pantry_item.AddPantryItemController;
import interface_adapter.add_pantry_item.AddPantryItemPresenter;
import interface_adapter.add_pantry_item.AddPantryItemViewModel;
import interface_adapter.generate_shopping_list.GenerateShoppingListController;
import interface_adapter.generate_shopping_list.GenerateShoppingListPresenter;
import interface_adapter.load_meal_plan.LoadMealPlanController;
import interface_adapter.load_meal_plan.LoadMealPlanPresenter;
import interface_adapter.load_pantry.LoadPantryController;
import interface_adapter.load_pantry.LoadPantryPresenter;
import interface_adapter.load_shopping_list.LoadShoppingListController;
import interface_adapter.load_shopping_list.LoadShoppingListPresenter;
import interface_adapter.meal_plan.MealPlanViewModel;
import interface_adapter.move_planned_meal.MovePlannedMealController;
import interface_adapter.move_planned_meal.MovePlannedMealPresenter;
import interface_adapter.pantry.PantryViewModel;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.remove_pantry_item.RemovePantryItemController;
import interface_adapter.remove_pantry_item.RemovePantryItemPresenter;
import interface_adapter.remove_planned_meal.RemovePlannedMealController;
import interface_adapter.remove_planned_meal.RemovePlannedMealPresenter;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesOpenErrorTarget;
import interface_adapter.search_recipes.SearchRecipesPresenter;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.shopping_list.ShoppingListViewModel;
import interface_adapter.toggle_bought.ToggleBoughtController;
import interface_adapter.toggle_bought.ToggleBoughtPresenter;
import interface_adapter.update_stock_level.UpdateStockLevelController;
import interface_adapter.update_stock_level.UpdateStockLevelPresenter;
import interface_adapter.view_recipe.ViewRecipeController;
import interface_adapter.view_recipe.ViewRecipePresenter;
import use_case.add_pantry_item.AddPantryItemInteractor;
import use_case.add_to_meal_plan.AddToMealPlanInteractor;
import use_case.add_pantry_item.FridgeIngredientCatalog;
import use_case.generate_shopping_list.DefaultShoppingNeedPolicy;
import use_case.generate_shopping_list.GenerateShoppingListInteractor;
import use_case.load_meal_plan.LoadMealPlanInteractor;
import use_case.load_pantry.LoadPantryInteractor;
import use_case.load_shopping_list.LoadShoppingListInteractor;
import use_case.move_planned_meal.MovePlannedMealInteractor;
import use_case.remove_pantry_item.RemovePantryItemInteractor;
import use_case.remove_planned_meal.RemovePlannedMealInteractor;
import use_case.search_recipes.SearchRecipesInteractor;
import use_case.toggle_bought.ToggleBoughtInteractor;
import use_case.update_stock_level.UpdateStockLevelInteractor;
import use_case.view_recipe.ViewRecipeInteractor;
import view.AddPantryItemDialog;
import view.MealPlanView;
import view.NavigationBar;
import view.PantryView;
import view.RecipeDetailView;
import view.RecipeSearchView;
import view.ShoppingListView;
import view.ViewManager;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Window;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.BiConsumer;

/**
 * Builds the main MealMate window step by step, like ca-login's AppBuilder.
 *
 * <p>Each {@code addXxx} method creates one page, wires it to its
 * controllers, presenters and data access objects, registers it with the
 * ViewManager and adds its button to the navigation bar.</p>
 */
public class AppBuilder {

    private static final String FRIDGE_VIEW_NAME = "fridge";
    private static final String COOK_VIEW_NAME = "cook";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager =
            new ViewManager(cardPanel, cardLayout, viewManagerModel);
    private final NavigationBar navigationBar =
            new NavigationBar(viewManagerModel);

    private final FileMealPlanDataAccessObject mealPlanDataAccess;
    private final FilePantryDataAccessObject pantryDataAccess;
    private final FileShoppingListDataAccessObject shoppingListDataAccess;
    private final MealDbRecipeDataAccessObject recipeDataAccess =
            new MealDbRecipeDataAccessObject();
    private final InMemoryRecipeSnapshotDataAccessObject recipeSnapshots =
            new InMemoryRecipeSnapshotDataAccessObject();
    private final FileCookingLogDataAccessObject cookingLogDataAccess;

    private String firstViewName;

    /**
     * Creates a builder whose pages read and save their files in the given
     * folder: {@code mealplans.json}, {@code pantry.json} and
     * {@code shopping_list.json} and {@code cooking_log.json}.
     *
     * @param dataFolder the folder for the data files, usually {@code data}
     */
    public AppBuilder(Path dataFolder) {
        mealPlanDataAccess = new FileMealPlanDataAccessObject(
                dataFolder.resolve("mealplans.json"));
        pantryDataAccess = new FilePantryDataAccessObject(
                dataFolder.resolve("pantry.json"));
        shoppingListDataAccess = new FileShoppingListDataAccessObject(
                dataFolder.resolve("shopping_list.json"));
        cookingLogDataAccess = new FileCookingLogDataAccessObject(
                dataFolder.resolve("cooking_log.json"));
    }

    /**
     * Adds the Recipes page (Use Case 1a) and the recipe details page (1b),
     * with "Add to plan" (1c) on the details page.
     * The details page has no navigation button: it is opened by choosing a
     * search result, and its "Back" button returns to the Recipes page.
     *
     * @return this builder
     */
    public AppBuilder addRecipesView() {
        final SearchRecipesViewModel searchViewModel =
                new SearchRecipesViewModel();
        final RecipeDetailViewModel detailViewModel =
                new RecipeDetailViewModel();
        final RecipeSearchView searchView =
                new RecipeSearchView(searchViewModel);
        searchView.setSearchRecipesController(new SearchRecipesController(
                new SearchRecipesInteractor(recipeDataAccess,
                        new SearchRecipesPresenter(searchViewModel))));
        searchView.setViewRecipeController(new ViewRecipeController(
                new ViewRecipeInteractor(recipeDataAccess, recipeSnapshots,
                        new ViewRecipePresenter(detailViewModel,
                                viewManagerModel,
                                SearchRecipesViewModel.VIEW_NAME,
                                new SearchRecipesOpenErrorTarget(
                                        searchViewModel)))));
        addPage("Recipes", SearchRecipesViewModel.VIEW_NAME,
                searchView, () -> { });
        final RecipeDetailView detailView =
                new RecipeDetailView(detailViewModel, viewManagerModel);
        detailView.setAddToMealPlanController(new AddToMealPlanController(
                new AddToMealPlanInteractor(recipeSnapshots,
                        mealPlanDataAccess,
                        new AddToMealPlanPresenter(detailViewModel),
                        Clock.systemDefaultZone())));
        viewManager.addView(RecipeDetailViewModel.VIEW_NAME, detailView,
                () -> { });
        return this;
    }

    /**
     * Adds the Fridge page (Use Case 2). Uses the same
     * {@link FilePantryDataAccessObject} as the shopping list.
     *
     * @return this builder
     */
    public AppBuilder addFridgeView() {
        return addFridgeView(null);
    }

    /**
     * Adds the Fridge page with a catalog loaded when the user opens Add.
     *
     * @param loadCatalog loads the catalog used for suggestions and validation
     * @return this builder
     */
    public AppBuilder addFridgeView(Callable<FridgeIngredientCatalog> loadCatalog) {
        return addFridgeView(loadCatalog, AddPantryItemDialog::open);
    }

    AppBuilder addFridgeView(Callable<FridgeIngredientCatalog> loadCatalog,
                             BiConsumer<AddPantryItemDialog, Window> openDialog) {
        final PantryViewModel viewModel = new PantryViewModel();
        final LoadPantryController loadController =
                new LoadPantryController(new LoadPantryInteractor(
                        pantryDataAccess,
                        new LoadPantryPresenter(viewModel),
                        Clock.systemDefaultZone()));
        final UpdateStockLevelController updateController =
                new UpdateStockLevelController(new UpdateStockLevelInteractor(
                        pantryDataAccess, new UpdateStockLevelPresenter(viewModel)));
        final RemovePantryItemController removeController =
                new RemovePantryItemController(new RemovePantryItemInteractor(
                        pantryDataAccess, new RemovePantryItemPresenter(viewModel)));
        final PantryView view =
                new PantryView(viewModel, loadController, updateController, removeController);
        if (loadCatalog != null) {
            view.enableAdding(() -> loadCatalogAndOpen(view, viewModel, loadCatalog, openDialog));
        }
        return addPage("Fridge", FRIDGE_VIEW_NAME, view, view::onShown);
    }

    private void loadCatalogAndOpen(PantryView view, PantryViewModel viewModel,
                                    Callable<FridgeIngredientCatalog> loadCatalog,
                                    BiConsumer<AddPantryItemDialog, Window> openDialog) {
        view.setAddLoading(true);
        new SwingWorker<FridgeIngredientCatalog, Void>() {
            @Override
            protected FridgeIngredientCatalog doInBackground() throws Exception {
                return loadCatalog.call();
            }

            @Override
            protected void done() {
                try {
                    final FridgeIngredientCatalog catalog = get();
                    if (view.isVisible()) {
                        viewModel.showError("");
                        showAddIngredient(view, catalog, openDialog);
                    }
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    viewModel.showError("Could not load the ingredient catalog. Try Add again.");
                }
                catch (ExecutionException exception) {
                    viewModel.showError("Could not load the ingredient catalog. Try Add again.");
                }
                finally {
                    view.setAddLoading(false);
                }
            }
        }.execute();
    }

    private void showAddIngredient(PantryView view, FridgeIngredientCatalog catalog,
                                   BiConsumer<AddPantryItemDialog, Window> openDialog) {
        final AddPantryItemViewModel model = new AddPantryItemViewModel();
        final AddPantryItemController controller = new AddPantryItemController(
                new AddPantryItemInteractor(pantryDataAccess, catalog,
                        new AddPantryItemPresenter(model), Clock.systemDefaultZone()));
        final AddPantryItemDialog dialog = new AddPantryItemDialog(controller, model, catalog::suggest);
        openDialog.accept(dialog, SwingUtilities.getWindowAncestor(view));
        if (model.getState().saved()) {
            view.onShown();
        }
    }

    /**
     * Adds the Meal Plan page (Use Case 3). Same wiring as MealPlanDemo, but
     * the meal plans come from the file instead of memory.
     *
     * @return this builder
     */
    public AppBuilder addMealPlanView() {
        final MealPlanViewModel viewModel = new MealPlanViewModel();
        final LoadMealPlanController loadController =
                new LoadMealPlanController(new LoadMealPlanInteractor(
                        mealPlanDataAccess,
                        new LoadMealPlanPresenter(viewModel)));
        final RemovePlannedMealController removeController =
                new RemovePlannedMealController(new RemovePlannedMealInteractor(
                        mealPlanDataAccess,
                        new RemovePlannedMealPresenter(viewModel)));
        final MovePlannedMealController moveController =
                new MovePlannedMealController(new MovePlannedMealInteractor(
                        mealPlanDataAccess,
                        new MovePlannedMealPresenter(viewModel)));
        final MealPlanView view = new MealPlanView(
                viewModel, loadController, removeController, moveController);
        return addPage("Meal Plan", MealPlanViewModel.VIEW_NAME,
                view, view::onShown);
    }

    /**
     * Adds the Shopping List page (Use Case 4). Same wiring as
     * ShoppingListDemo, without the sample data.
     *
     * @return this builder
     */
    public AppBuilder addShoppingListView() {
        final ShoppingListViewModel viewModel = new ShoppingListViewModel();
        final LoadShoppingListController loadController =
                new LoadShoppingListController(new LoadShoppingListInteractor(
                        shoppingListDataAccess,
                        new LoadShoppingListPresenter(viewModel)));
        final GenerateShoppingListController generateController =
                new GenerateShoppingListController(
                        new GenerateShoppingListInteractor(
                                mealPlanDataAccess,
                                pantryDataAccess,
                                shoppingListDataAccess,
                                new DefaultShoppingNeedPolicy(),
                                new GenerateShoppingListPresenter(viewModel),
                                Clock.systemDefaultZone()));
        final ToggleBoughtController toggleController =
                new ToggleBoughtController(new ToggleBoughtInteractor(
                        shoppingListDataAccess,
                        new ToggleBoughtPresenter(viewModel)));
        final ShoppingListView view = new ShoppingListView(viewModel,
                loadController, generateController, toggleController);
        return addPage("Shopping List", ShoppingListViewModel.VIEW_NAME,
                view, view::onShown);
    }

    /**
     * Adds Cook and its History screen using the app's shared data stores.
     *
     * @return this builder
     */
    public AppBuilder addCookView() {
        final CookingScreens view = new CookingScreens(mealPlanDataAccess,
                pantryDataAccess, cookingLogDataAccess, Clock.systemDefaultZone());
        return addPage("Cook", COOK_VIEW_NAME, view, view::onShown);
    }

    /**
     * Puts the navigation bar on top and the pages below it, and shows the
     * first page that was added.
     *
     * @return the panel holding the whole app
     */
    public JPanel buildMainPanel() {
        final JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(navigationBar, BorderLayout.NORTH);
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        if (firstViewName != null) {
            viewManagerModel.setState(firstViewName);
            viewManagerModel.firePropertyChanged();
        }
        return mainPanel;
    }

    /**
     * Creates the main window around {@link #buildMainPanel()}.
     *
     * @return the main window, not visible yet
     */
    public JFrame build() {
        final JFrame application = new JFrame("MealMate");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(buildMainPanel());
        return application;
    }

    private AppBuilder addPage(String label, String viewName,
                               JComponent page, Runnable onShown) {
        viewManager.addView(viewName, page, onShown);
        navigationBar.addButton(label, viewName);
        if (firstViewName == null) {
            firstViewName = viewName;
        }
        return this;
    }
}

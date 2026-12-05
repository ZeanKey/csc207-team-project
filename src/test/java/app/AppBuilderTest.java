package app;

import data_access.FileCookingLogDataAccessObject;
import data_access.FileMealPlanDataAccessObject;
import data_access.FilePantryDataAccessObject;
import data_access.FileShoppingListDataAccessObject;
import entity.CookingRecord;
import entity.IngredientName;
import entity.MealPlan;
import entity.MealSlot;
import entity.MealType;
import entity.Pantry;
import entity.PantryItem;
import entity.PlannedMeal;
import entity.RecipeIngredient;
import entity.ShoppingItem;
import entity.ShoppingList;
import entity.StockLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_pantry_item.FridgeIngredientCatalog;
import view.MealPlanView;
import view.PantryView;
import view.RecipeDetailView;
import view.RecipeSearchView;
import view.ShoppingListView;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Drives the main panel through its navigation buttons, with data files in a
 * temporary folder.
 */
class AppBuilderTest {

    @TempDir
    Path dataFolder;

    @Test
    void navButtonsSwitchPagesAndReloadThemFromFile() {
        final LocalDate monday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        new FileShoppingListDataAccessObject(
                dataFolder.resolve("shopping_list.json"))
                .saveShoppingList(new ShoppingList(monday, List.of(
                        new ShoppingItem(IngredientName.fromRawName("Garlic"),
                                ShoppingItem.Reason.MISSING, Set.of("Pasta")))));

        final Pantry pantry = new Pantry();
        pantry.add(new PantryItem(IngredientName.fromRawName("Milk"),
                monday.plusDays(2), StockLevel.LOW));
        new FilePantryDataAccessObject(dataFolder.resolve("pantry.json"))
                .savePantry(pantry);

        final JPanel mainPanel = new AppBuilder(dataFolder)
                .addRecipesView()
                .addFridgeView()
                .addMealPlanView()
                .addShoppingListView()
                .addCookView()
                .buildMainPanel();

        assertFalse(visiblePage(mainPanel) instanceof ShoppingListView);

        click(navButton(mainPanel, "Shopping List"));
        final Component shoppingPage = visiblePage(mainPanel);
        assertInstanceOf(ShoppingListView.class, shoppingPage);
        assertNotNull(findCheckBox((Container) shoppingPage, "Garlic"));

        click(navButton(mainPanel, "Meal Plan"));
        assertInstanceOf(MealPlanView.class, visiblePage(mainPanel));

        click(navButton(mainPanel, "Fridge"));
        final Component fridgePage = visiblePage(mainPanel);
        assertInstanceOf(PantryView.class, fridgePage);
        assertTrue(tableContains((Container) fridgePage, "Milk"));
        assertEquals(1, fridgeTable((Container) fridgePage).getRowCount());
    }

    @Test
    void recipesIsTheFirstPageAndDetailsHaveNoNavButton() {
        final JPanel mainPanel = new AppBuilder(dataFolder)
                .addRecipesView()
                .addFridgeView()
                .buildMainPanel();

        assertInstanceOf(RecipeSearchView.class, visiblePage(mainPanel));
        final Container cardPanel =
                (Container) part(mainPanel, BorderLayout.CENTER);
        boolean hasDetailsPage = false;
        for (Component page : cardPanel.getComponents()) {
            hasDetailsPage |= page instanceof RecipeDetailView;
        }
        assertTrue(hasDetailsPage);
        final Container navigationBar =
                (Container) part(mainPanel, BorderLayout.NORTH);
        assertEquals(2, navigationBar.getComponentCount());
    }

    @Test
    void stockChangeFromFridgeNavigationUpdatesTheSharedPantryFile() throws Exception {
        final Path file = dataFolder.resolve("pantry.json");
        final IngredientName milk = IngredientName.fromRawName("Milk");
        final Pantry pantry = new Pantry();
        pantry.add(new PantryItem(milk, null, StockLevel.ENOUGH));
        new FilePantryDataAccessObject(file).savePantry(pantry);

        SwingUtilities.invokeAndWait(() -> {
            final JPanel panel = new AppBuilder(dataFolder)
                    .addRecipesView().addFridgeView().buildMainPanel();
            navButton(panel, "Fridge").doClick(0);
            final PantryView view = assertInstanceOf(PantryView.class, visiblePage(panel));
            final JTable table = fridgeTable(view);
            assertEquals("Enough", table.getValueAt(0, 2));
            table.setRowSelectionInterval(0, 0);
            final JButton low = assertInstanceOf(JButton.class,
                    findVisible(view, child -> child instanceof JButton button
                            && "Mark running low".equals(button.getText())));
            low.doClick(0);
            assertEquals("Running low", table.getValueAt(0, 2));
        });

        final Pantry reloaded = new FilePantryDataAccessObject(file).loadPantry();
        assertEquals(StockLevel.LOW, reloaded.find(milk).orElseThrow().getStockLevel());
    }

    @Test
    void removingFromFridgeUpdatesTheTableAndSurvivesReopeningTheApp() throws Exception {
        final Path file = dataFolder.resolve("pantry.json");
        final IngredientName tomatoes = IngredientName.fromRawName("Tomatoes");
        final IngredientName garlic = IngredientName.fromRawName("Garlic");
        final Pantry pantry = new Pantry();
        pantry.add(new PantryItem(tomatoes, LocalDate.now().plusDays(2), StockLevel.ENOUGH));
        pantry.add(new PantryItem(garlic, null, StockLevel.LOW));
        new FilePantryDataAccessObject(file).savePantry(pantry);

        SwingUtilities.invokeAndWait(() -> {
            final JPanel panel = new AppBuilder(dataFolder)
                    .addRecipesView().addFridgeView().buildMainPanel();
            navButton(panel, "Fridge").doClick(0);
            final PantryView view = assertInstanceOf(PantryView.class, visiblePage(panel));
            final JTable table = fridgeTable(view);
            final JButton remove = visibleButton(view, "Remove");
            assertEquals("Tomatoes", table.getValueAt(0, 0));
            assertFalse(remove.isEnabled());

            table.setRowSelectionInterval(0, 0);
            assertTrue(remove.isEnabled());
            remove.doClick(0);
            assertEquals(1, table.getRowCount());
            assertEquals("Garlic", table.getValueAt(0, 0));
            assertFalse(remove.isEnabled());

            final JPanel reopened = new AppBuilder(dataFolder).addFridgeView().buildMainPanel();
            final PantryView reopenedFridge = assertInstanceOf(PantryView.class,
                    visiblePage(reopened));
            assertEquals(1, fridgeTable(reopenedFridge).getRowCount());
            assertEquals("Garlic", fridgeTable(reopenedFridge).getValueAt(0, 0));
        });

        final Pantry reloaded = new FilePantryDataAccessObject(file).loadPantry();
        assertTrue(reloaded.find(IngredientName.fromRawName("Tomato")).isEmpty());
        assertEquals(StockLevel.LOW, reloaded.find(garlic).orElseThrow().getStockLevel());
    }

    @Test
    void removingAnItemThatIsAlreadyGoneDisplaysTheError() throws Exception {
        final FilePantryDataAccessObject dao =
                new FilePantryDataAccessObject(dataFolder.resolve("pantry.json"));
        final IngredientName milk = IngredientName.fromRawName("Milk");
        final IngredientName garlic = IngredientName.fromRawName("Garlic");
        final Pantry pantry = new Pantry();
        pantry.add(new PantryItem(milk, LocalDate.now(), StockLevel.ENOUGH));
        pantry.add(new PantryItem(garlic, null, StockLevel.LOW));
        dao.savePantry(pantry);

        SwingUtilities.invokeAndWait(() -> {
            final JPanel panel = new AppBuilder(dataFolder).addFridgeView().buildMainPanel();
            final PantryView view = assertInstanceOf(PantryView.class, visiblePage(panel));
            final JTable table = fridgeTable(view);
            table.setRowSelectionInterval(0, 0);
            pantry.remove(milk);
            dao.savePantry(pantry);

            visibleButton(view, "Remove").doClick(0);

            final JLabel status = assertInstanceOf(JLabel.class, part(view, BorderLayout.SOUTH));
            assertEquals("Ingredient is not in the pantry.", status.getText());
            assertEquals(2, table.getRowCount());
            assertTrue(dao.loadPantry().find(garlic).isPresent());
        });
    }

    @Test
    void addingAndRemovingFromTheSameFridgePagePersistsBothChanges() throws Exception {
        final IngredientName milk = IngredientName.fromRawName("Milk");
        final Set<IngredientName> known = new HashSet<>(Set.of(milk));
        final FridgeIngredientCatalog catalog = new FridgeIngredientCatalog() {
            @Override
            public boolean contains(IngredientName name) {
                return known.contains(name);
            }

            @Override
            public List<String> suggest(String query) {
                return known.stream().filter(name -> name.getKey().startsWith(query))
                        .map(IngredientName::getDisplayName)
                        .toList();
            }
        };

        final Path file = dataFolder.resolve("pantry.json");
        final FilePantryDataAccessObject dao = new FilePantryDataAccessObject(file);
        final CompletableFuture<Void> submitted = new CompletableFuture<>();
        final CompletableFuture<PantryView> fridge = new CompletableFuture<>();
        SwingUtilities.invokeAndWait(() -> {
            final JPanel panel = new AppBuilder(dataFolder).addRecipesView()
                    .addFridgeView(() -> {
                        assertFalse(SwingUtilities.isEventDispatchThread());
                        return catalog;
                    }, (dialog, owner) -> {
                        try {
                            assertTrue(SwingUtilities.isEventDispatchThread());
                            final JLabel label = assertInstanceOf(JLabel.class, findVisible(dialog,
                                    child -> child instanceof JLabel candidate
                                            && "Search ingredients".equals(candidate.getText())));
                            final JTextField query = assertInstanceOf(JTextField.class, label.getLabelFor());
                            final JList<?> choices = assertInstanceOf(JList.class,
                                    findVisible(dialog, child -> child instanceof JList<?>));
                            final JButton save = visibleButton(dialog, "Save");

                            query.setText("unknown");
                            assertFalse(save.isEnabled());
                            query.setText("mil");
                            assertEquals("Milk", choices.getModel().getElementAt(0));
                            choices.setSelectedIndex(0);

                            known.clear();
                            save.doClick(0);
                            assertNotNull(findVisible(dialog, child -> child instanceof JLabel feedback
                                    && "Unknown ingredient. Choose from the suggestions."
                                            .equals(feedback.getText())));
                            assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());

                            known.add(milk);
                            save.doClick(0);
                            submitted.complete(null);
                        }
                        catch (AssertionError | RuntimeException exception) {
                            submitted.completeExceptionally(exception);
                        }
                    }).buildMainPanel();
            navButton(panel, "Fridge").doClick(0);
            final PantryView view = assertInstanceOf(PantryView.class, visiblePage(panel));
            assertEquals(0, fridgeTable(view).getRowCount());

            final JButton add = visibleButton(view, "Add");
            add.doClick(0);
            assertFalse(add.isEnabled());
            fridge.complete(view);
        });
        submitted.get(5, TimeUnit.SECONDS);
        final PantryView view = fridge.join();
        SwingUtilities.invokeAndWait(() -> {
            assertTrue(visibleButton(view, "Add").isEnabled());
            assertEquals(1, fridgeTable(view).getRowCount());
            assertEquals("Milk", fridgeTable(view).getValueAt(0, 0));
            assertEquals("Enough", fridgeTable(view).getValueAt(0, 2));
            final PantryView reopened = assertInstanceOf(PantryView.class,
                    visiblePage(new AppBuilder(dataFolder).addFridgeView().buildMainPanel()));
            assertEquals("Milk", fridgeTable(reopened).getValueAt(0, 0));
            assertNull(findVisible(reopened, child -> child instanceof JButton button
                    && "Add".equals(button.getText())));

            assertEquals(StockLevel.ENOUGH, dao.loadPantry().find(milk).orElseThrow().getStockLevel());
            final JTable table = fridgeTable(view);
            table.setRowSelectionInterval(0, 0);
            visibleButton(view, "Remove").doClick(0);
            assertEquals(0, table.getRowCount());
        });
        assertTrue(dao.loadPantry().find(milk).isEmpty());
    }

    private static JButton visibleButton(Container view, String text) {
        return assertInstanceOf(JButton.class, findVisible(view,
                child -> child instanceof JButton button && text.equals(button.getText())));
    }

    @Test
    void cookAndHistoryReadTheirFilesThroughAppNavigation() {
        final LocalDate today = LocalDate.now();
        final LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        final MealSlot dinner = new MealSlot(DayOfWeek.MONDAY, MealType.DINNER);
        final MealPlan plan = new MealPlan(monday);
        plan.assign(dinner, new PlannedMeal("pasta", "Pasta", List.of()));
        new FileMealPlanDataAccessObject(dataFolder.resolve("mealplans.json"))
                .saveMealPlan(plan);

        final JPanel mainPanel = new AppBuilder(dataFolder)
                .addMealPlanView().addCookView().buildMainPanel();
        click(navButton(mainPanel, "Cook"));
        final CookingScreens cook = assertInstanceOf(CookingScreens.class, visiblePage(mainPanel));
        assertTrue(visibleListText(cook).contains("Pasta"));

        new FileCookingLogDataAccessObject(dataFolder.resolve("cooking_log.json"))
                .append(new CookingRecord("soup", "Soup", today, monday,
                        new MealSlot(DayOfWeek.MONDAY, MealType.LUNCH)));
        final JButton historyButton = assertInstanceOf(JButton.class,
                findVisible(cook, child -> child instanceof JButton button
                        && "History".equals(button.getText())));
        historyButton.doClick();
        assertTrue(visibleListText(cook).contains("Soup"));

        click(navButton(mainPanel, "Meal Plan"));
        click(navButton(mainPanel, "Cook"));
        assertTrue(visibleListText(cook).contains("Pasta"));
    }

    private static String visibleListText(Container panel) {
        final JList<?> list = assertInstanceOf(JList.class,
                findVisible(panel, child -> child instanceof JList<?>));
        return list.getModel().getElementAt(0).toString();
    }

    private static Component findVisible(Container panel, Predicate<Component> matches) {
        for (Component child : panel.getComponents()) {
            if (!child.isVisible()) {
                continue;
            }
            if (matches.test(child)) {
                return child;
            }
            if (child instanceof Container container) {
                final Component found = findVisible(container, matches);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Clicks a button on Swing's event dispatch thread, as a user would, so
     * the page switch has happened when this returns.
     */
    private static void click(JButton button) {
        try {
            SwingUtilities.invokeAndWait(button::doClick);
        }
        catch (InterruptedException | InvocationTargetException exception) {
            throw new AssertionError(exception);
        }
    }

    private static Component part(JPanel mainPanel, String position) {
        return ((BorderLayout) mainPanel.getLayout())
                .getLayoutComponent(position);
    }

    private static JButton navButton(JPanel mainPanel, String label) {
        final Container navigationBar =
                (Container) part(mainPanel, BorderLayout.NORTH);
        for (Component component : navigationBar.getComponents()) {
            if (component instanceof JButton
                    && label.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
        }
        throw new AssertionError("No nav button called " + label);
    }

    private static Component visiblePage(JPanel mainPanel) {
        final Container cardPanel =
                (Container) part(mainPanel, BorderLayout.CENTER);
        for (Component page : cardPanel.getComponents()) {
            if (page.isVisible()) {
                return page;
            }
        }
        throw new AssertionError("No page is visible");
    }

    private static JCheckBox findCheckBox(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JCheckBox
                    && text.equals(((JCheckBox) component).getText())) {
                return (JCheckBox) component;
            }
            if (component instanceof Container) {
                final JCheckBox found =
                        findCheckBox((Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JTable fridgeTable(Container fridgePage) {
        final BorderLayout layout = (BorderLayout) fridgePage.getLayout();
        final JScrollPane scroll =
                (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
        return (JTable) scroll.getViewport().getView();
    }

    private static boolean tableContains(Container fridgePage, String text) {
        final JTable table = fridgeTable(fridgePage);
        for (int row = 0; row < table.getRowCount(); row++) {
            final Object value = table.getValueAt(row, 0);
            if (text.equals(String.valueOf(value))) {
                return true;
            }
        }
        return false;
    }

    @Test
    void fridgeStockChangesAffectTheShoppingListAfterRegeneration() throws Exception {
        final IngredientName pantryName = IngredientName.fromRawName("Tomatoes");
        final IngredientName recipeName = IngredientName.fromRawName("Tomato");
        final LocalDate monday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        final FilePantryDataAccessObject pantryDao =
                new FilePantryDataAccessObject(dataFolder.resolve("pantry.json"));
        final FileShoppingListDataAccessObject shoppingDao =
                new FileShoppingListDataAccessObject(dataFolder.resolve("shopping_list.json"));
        final Pantry pantry = new Pantry();
        pantry.add(new PantryItem(pantryName, null, StockLevel.ENOUGH));
        pantryDao.savePantry(pantry);

        final MealPlan plan = new MealPlan(monday);
        plan.assign(new MealSlot(DayOfWeek.MONDAY, MealType.DINNER),
                new PlannedMeal("soup", "Soup",
                        List.of(new RecipeIngredient(recipeName, "1 cup"))));
        new FileMealPlanDataAccessObject(dataFolder.resolve("mealplans.json")).saveMealPlan(plan);

        SwingUtilities.invokeAndWait(() -> {
            final JPanel app = new AppBuilder(dataFolder).addMealPlanView()
                    .addFridgeView().addShoppingListView().buildMainPanel();

            navButton(app, "Fridge").doClick(0);
            final PantryView fridge = assertInstanceOf(PantryView.class, visiblePage(app));
            final JTable table = fridgeTable(fridge);
            assertEquals("Tomatoes", table.getValueAt(0, 0));
            assertEquals("Enough", table.getValueAt(0, 2));
            table.setRowSelectionInterval(0, 0);
            pageButton(fridge, "Mark running low").doClick(0);
            assertEquals("Running low", table.getValueAt(0, 2));
            assertEquals(StockLevel.LOW, pantryDao.loadPantry().find(pantryName)
                    .orElseThrow().getStockLevel());

            navButton(app, "Shopping List").doClick(0);
            final ShoppingListView shopping = assertInstanceOf(
                    ShoppingListView.class, visiblePage(app));
            pageButton(shopping, "Generate").doClick(0);
            assertNotNull(findCheckBox(shopping, "Tomato"));
            final ShoppingItem item = shoppingDao.loadShoppingList(monday).find(recipeName);
            assertNotNull(item);
            assertEquals(ShoppingItem.Reason.LOW, item.getReason());

            navButton(app, "Fridge").doClick(0);
            assertEquals("Running low", table.getValueAt(0, 2));
            table.setRowSelectionInterval(0, 0);
            pageButton(fridge, "Mark enough").doClick(0);
            navButton(app, "Shopping List").doClick(0);
            pageButton(shopping, "Generate").doClick(0);
            assertTrue(shoppingDao.loadShoppingList(monday).getItems().isEmpty());

            final JPanel reopened = new AppBuilder(dataFolder).addFridgeView().buildMainPanel();
            final PantryView reopenedFridge = assertInstanceOf(
                    PantryView.class, visiblePage(reopened));
            assertEquals("Enough", fridgeTable(reopenedFridge).getValueAt(0, 2));
        });
    }

    private static JButton pageButton(Container page, String label) {
        return assertInstanceOf(JButton.class, findVisible(page,
                child -> child instanceof JButton button && label.equals(button.getText())));
    }
}

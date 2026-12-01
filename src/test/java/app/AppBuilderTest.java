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
import entity.ShoppingItem;
import entity.ShoppingList;
import entity.StockLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.MealPlanView;
import view.PantryView;
import view.ShoppingListView;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
                .addRecipesPlaceholder()
                .addFridgeView()
                .addMealPlanView()
                .addShoppingListView()
                .addCookView()
                .buildMainPanel();

        assertFalse(visiblePage(mainPanel) instanceof ShoppingListView);

        navButton(mainPanel, "Shopping List").doClick();
        final Component shoppingPage = visiblePage(mainPanel);
        assertInstanceOf(ShoppingListView.class, shoppingPage);
        assertNotNull(findCheckBox((Container) shoppingPage, "Garlic"));

        navButton(mainPanel, "Meal Plan").doClick();
        assertInstanceOf(MealPlanView.class, visiblePage(mainPanel));

        navButton(mainPanel, "Fridge").doClick();
        final Component fridgePage = visiblePage(mainPanel);
        assertInstanceOf(PantryView.class, fridgePage);
        assertTrue(tableContains((Container) fridgePage, "Milk"));
        assertEquals(1, fridgeTable((Container) fridgePage).getRowCount());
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
                    .addRecipesPlaceholder().addFridgeView().buildMainPanel();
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
                    .addRecipesPlaceholder().addFridgeView().buildMainPanel();
            navButton(panel, "Fridge").doClick(0);
            final PantryView view = assertInstanceOf(PantryView.class, visiblePage(panel));
            final JTable table = fridgeTable(view);
            final JButton remove = removeButton(view);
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

            removeButton(view).doClick(0);

            final JLabel status = assertInstanceOf(JLabel.class, part(view, BorderLayout.SOUTH));
            assertEquals("Ingredient is not in the pantry.", status.getText());
            assertEquals(2, table.getRowCount());
            assertTrue(dao.loadPantry().find(garlic).isPresent());
        });
    }

    private static JButton removeButton(PantryView view) {
        return assertInstanceOf(JButton.class, findVisible(view, child -> child instanceof JButton button
                && "Remove".equals(button.getText())));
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
        navButton(mainPanel, "Cook").doClick();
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

        navButton(mainPanel, "Meal Plan").doClick();
        navButton(mainPanel, "Cook").doClick();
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
}

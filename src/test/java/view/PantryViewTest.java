package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import data_access.FilePantryDataAccessObject;
import entity.IngredientName;
import entity.Pantry;
import entity.PantryItem;
import entity.StockLevel;
import interface_adapter.load_pantry.LoadPantryController;
import interface_adapter.load_pantry.LoadPantryPresenter;
import interface_adapter.pantry.PantryViewModel;
import interface_adapter.update_stock_level.UpdateStockLevelController;
import interface_adapter.update_stock_level.UpdateStockLevelPresenter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.load_pantry.LoadPantryInteractor;
import use_case.update_stock_level.UpdateStockLevelInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PantryViewTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-11-24T12:00:00Z"), ZoneOffset.UTC);

    @TempDir
    private Path directory;

    @Test
    void showsTheSavedInventoryAndReloadsWhenShownAgain() throws Exception {
        final FilePantryDataAccessObject dao =
                new FilePantryDataAccessObject(directory.resolve("pantry.json"));
        final LocalDate today = LocalDate.now(CLOCK);
        final Pantry inventory = new Pantry();
        inventory.add(new PantryItem(IngredientName.fromRawName("Garlic"), null, StockLevel.ENOUGH));
        inventory.add(new PantryItem(IngredientName.fromRawName("Milk"), today.plusDays(2),
                StockLevel.LOW));
        inventory.add(new PantryItem(IngredientName.fromRawName("Spinach"), today.minusDays(1),
                StockLevel.ENOUGH));
        dao.savePantry(inventory);

        SwingUtilities.invokeAndWait(() -> {
            final PantryView view = buildView(dao);
            final JTable table = table(view);

            view.onShown();

            assertEquals(3, table.getRowCount());
            assertEquals("Spinach", table.getValueAt(0, 0));
            assertEquals("Expired", table.getValueAt(0, 3));
            assertEquals("Milk", table.getValueAt(1, 0));
            assertEquals(today.plusDays(2).toString(), table.getValueAt(1, 1));
            assertEquals("Running low", table.getValueAt(1, 2));
            assertEquals("Expiring soon", table.getValueAt(1, 3));
            assertTrue(table.prepareRenderer(table.getCellRenderer(1, 3), 1, 3).getFont().isBold());
            assertEquals("Garlic", table.getValueAt(2, 0));
            assertEquals("—", table.getValueAt(2, 1));
            assertFalse(table.isCellEditable(1, 0));

            dao.savePantry(new Pantry());
            view.onShown();

            assertEquals(0, table.getRowCount());
            assertEquals("No ingredients in the fridge.", statusLabel(view).getText());
        });
    }

    @Test
    void showsAnErrorWhenTheSavedInventoryCannotBeRead() throws Exception {
        final Path file = directory.resolve("pantry.json");
        Files.writeString(file, "{invalid");
        final FilePantryDataAccessObject dao = new FilePantryDataAccessObject(file);

        SwingUtilities.invokeAndWait(() -> {
            final PantryView view = buildView(dao);
            view.onShown();
            assertEquals("Could not load the fridge inventory.", statusLabel(view).getText());
        });
    }

    @Test
    void stockButtonsUpdateTheSelectedRowAndSaveBothLevels() throws Exception {
        final Path file = directory.resolve("pantry.json");
        final FilePantryDataAccessObject dao = new FilePantryDataAccessObject(file);
        final IngredientName milk = IngredientName.fromRawName("Fresh_Milk");
        final IngredientName garlic = IngredientName.fromRawName("Garlic");
        final Pantry inventory = new Pantry();
        inventory.add(new PantryItem(milk, LocalDate.now(CLOCK), StockLevel.ENOUGH));
        inventory.add(new PantryItem(garlic, null, StockLevel.ENOUGH));
        dao.savePantry(inventory);

        SwingUtilities.invokeAndWait(() -> {
            final PantryView view = buildStockView(dao);
            final JTable table = table(view);
            final JButton low = stockButton(view, "Mark running low");
            final JButton enough = stockButton(view, "Mark enough");
            view.onShown();
            assertFalse(low.isEnabled());
            assertFalse(enough.isEnabled());

            table.setRowSelectionInterval(0, 0);
            assertTrue(low.isEnabled());
            low.doClick(0);
            assertEquals("Running low", table.getValueAt(0, 2));
            assertEquals("Enough", table.getValueAt(1, 2));
            final Pantry reloaded = new FilePantryDataAccessObject(file).loadPantry();
            assertEquals(StockLevel.LOW, reloaded.find(milk).orElseThrow().getStockLevel());
            assertEquals(StockLevel.ENOUGH, reloaded.find(garlic).orElseThrow().getStockLevel());

            table.setRowSelectionInterval(0, 0);
            enough.doClick(0);
            assertEquals("Enough", table.getValueAt(0, 2));
            assertEquals(StockLevel.ENOUGH, dao.loadPantry().find(milk).orElseThrow().getStockLevel());
        });
    }

    @Test
    void showsTheErrorIfTheSelectedItemIsNoLongerInTheSavedInventory() throws Exception {
        final FilePantryDataAccessObject dao =
                new FilePantryDataAccessObject(directory.resolve("pantry.json"));
        final Pantry inventory = new Pantry();
        inventory.add(new PantryItem(IngredientName.fromRawName("Milk"), null, StockLevel.ENOUGH));
        dao.savePantry(inventory);

        SwingUtilities.invokeAndWait(() -> {
            final PantryView view = buildStockView(dao);
            final JTable table = table(view);
            view.onShown();
            table.setRowSelectionInterval(0, 0);
            dao.savePantry(new Pantry());

            stockButton(view, "Mark running low").doClick(0);

            assertEquals("Ingredient is not in the pantry.", statusLabel(view).getText());
            assertEquals("Enough", table.getValueAt(0, 2));
            assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());
        });
    }

    private static PantryView buildView(FilePantryDataAccessObject dao) {
        final PantryViewModel model = new PantryViewModel();
        return new PantryView(model, loadController(dao, model));
    }

    private static PantryView buildStockView(FilePantryDataAccessObject dao) {
        final PantryViewModel model = new PantryViewModel();
        final UpdateStockLevelController update = new UpdateStockLevelController(
                new UpdateStockLevelInteractor(dao, new UpdateStockLevelPresenter(model)));
        return new PantryView(model, loadController(dao, model), update);
    }

    private static LoadPantryController loadController(
            FilePantryDataAccessObject dao, PantryViewModel model) {
        return new LoadPantryController(
                new LoadPantryInteractor(dao, new LoadPantryPresenter(model), CLOCK));
    }

    private static JTable table(PantryView view) {
        final JScrollPane scroll = (JScrollPane) part(view, BorderLayout.CENTER);
        return (JTable) scroll.getViewport().getView();
    }

    private static JButton stockButton(PantryView view, String label) {
        final JPanel header = (JPanel) part(view, BorderLayout.NORTH);
        final JPanel controls = (JPanel) part(header, BorderLayout.EAST);
        for (Component component : controls.getComponents()) {
            if (component instanceof JButton button && label.equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("No stock button with label: " + label);
    }

    private static JLabel statusLabel(PantryView view) {
        return (JLabel) part(view, BorderLayout.SOUTH);
    }

    private static Component part(JPanel panel, String position) {
        return ((BorderLayout) panel.getLayout()).getLayoutComponent(position);
    }
}

package view;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.function.Predicate;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import data_access.FilePantryDataAccessObject;
import entity.IngredientName;
import entity.PantryItem;
import entity.StockLevel;
import interface_adapter.add_pantry_item.AddPantryItemController;
import interface_adapter.add_pantry_item.AddPantryItemPresenter;
import interface_adapter.add_pantry_item.AddPantryItemViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_pantry_item.AddPantryItemInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddPantryItemDialogTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void savesOnlyASelectedSuggestionAndReportsDateErrors(@TempDir Path directory)
            throws Exception {
        final Path file = directory.resolve("pantry.json");
        final FilePantryDataAccessObject dao = new FilePantryDataAccessObject(file);

        SwingUtilities.invokeAndWait(() -> {
            final AddPantryItemViewModel model = new AddPantryItemViewModel();
            final AddPantryItemDialog dialog = buildDialog(dao, model);
            final JTextField query = field(dialog, "Search ingredients");
            final JTextField expiry = field(dialog, "Expiry date (optional, YYYY-MM-DD)");
            final JList<?> suggestions = find(dialog, JList.class, list -> true);
            final JButton save = find(dialog, JButton.class, b -> "Save".equals(b.getText()));
            final JLabel feedback = find(dialog, JLabel.class, label -> "Save feedback".equals(
                    label.getAccessibleContext().getAccessibleName()));

            query.setText("mil");
            assertEquals("Milk", suggestions.getModel().getElementAt(0));
            assertFalse(save.isEnabled());
            suggestions.setSelectedIndex(0);
            assertTrue(save.isEnabled());

            expiry.setText("2026-12-32");
            save.doClick(0);
            assertEquals("Enter a valid date in YYYY-MM-DD format.", feedback.getText());
            assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());

            expiry.setText("2026-11-30");
            save.doClick(0);
            assertEquals("Expiry date cannot be in the past.", feedback.getText());
            assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());

            expiry.setText("");
            save.doClick(0);
            assertTrue(model.getState().saved());
        });

        final PantryItem saved = new FilePantryDataAccessObject(file).loadPantry()
                .find(IngredientName.fromRawName("Milk")).orElseThrow();
        assertEquals(StockLevel.ENOUGH, saved.getStockLevel());
        assertNull(saved.getExpiryDate());
    }

    @Test
    void editingTheQueryClearsTheOldSelection(@TempDir Path directory) throws Exception {
        final FilePantryDataAccessObject dao =
                new FilePantryDataAccessObject(directory.resolve("pantry.json"));

        SwingUtilities.invokeAndWait(() -> {
            final AddPantryItemDialog dialog = buildDialog(dao, new AddPantryItemViewModel());
            final JTextField query = field(dialog, "Search ingredients");
            final JList<?> suggestions = find(dialog, JList.class, list -> true);
            final JButton save = find(dialog, JButton.class, b -> "Save".equals(b.getText()));
            query.setText("mil");
            suggestions.setSelectedIndex(0);
            assertTrue(save.isEnabled());

            query.setText("unknown name");
            assertTrue(suggestions.isSelectionEmpty());
            assertEquals(0, suggestions.getModel().getSize());
            assertFalse(save.isEnabled());
            assertNotNull(find(dialog, JLabel.class, label -> "No matching ingredients."
                    .equals(label.getText())));
            save.doClick(0);
            assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());
        });
    }

    private static AddPantryItemDialog buildDialog(
            FilePantryDataAccessObject dao, AddPantryItemViewModel model) {
        final IngredientName known = IngredientName.fromRawName("Milk");
        final AddPantryItemController controller = new AddPantryItemController(
                new AddPantryItemInteractor(dao, known::equals,
                        new AddPantryItemPresenter(model), CLOCK));
        return new AddPantryItemDialog(controller, model,
                query -> "mil".equals(query) ? List.of("Milk") : List.of());
    }

    private static JTextField field(Container root, String labelText) {
        final JLabel label = find(root, JLabel.class, l -> labelText.equals(l.getText()));
        assertNotNull(label);
        return (JTextField) label.getLabelFor();
    }

    private static <T extends Component> T find(
            Container root, Class<T> type, Predicate<T> predicate) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component) && predicate.test(type.cast(component))) {
                return type.cast(component);
            }
            if (component instanceof Container child) {
                final T result = find(child, type, predicate);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}

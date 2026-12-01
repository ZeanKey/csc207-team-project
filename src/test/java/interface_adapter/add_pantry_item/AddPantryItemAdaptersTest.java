package interface_adapter.add_pantry_item;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import data_access.FilePantryDataAccessObject;
import entity.IngredientName;
import entity.Pantry;
import entity.PantryItem;
import entity.StockLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_pantry_item.AddPantryItemInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddPantryItemAdaptersTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void publishesSaveAndValidationResultsWithoutSavingInvalidItems(@TempDir Path directory) {
        final Path file = directory.resolve("pantry.json");
        final FilePantryDataAccessObject dao = new FilePantryDataAccessObject(file);
        final AddPantryItemViewModel model = new AddPantryItemViewModel();
        final List<AddPantryItemViewModel.State> outcomes = new ArrayList<>();
        model.addListener(() -> outcomes.add(model.getState()));
        final IngredientName known = IngredientName.fromRawName("Fresh Milk");
        final AddPantryItemController controller = new AddPantryItemController(
                new AddPantryItemInteractor(dao, known::equals,
                        new AddPantryItemPresenter(model), CLOCK));
        final LocalDate today = LocalDate.now(CLOCK);
        final LocalDate expiry = today.plusDays(2);

        controller.execute("Fresh Milk", today.minusDays(1));
        assertTrue(dao.loadPantry().sortedByExpiry().isEmpty());

        controller.execute("Fresh Milk", expiry);
        controller.execute("fresh_milk", null);

        final AddPantryItemViewModel.State duplicate = new AddPantryItemViewModel.State(
                false, "Ingredient is already in the pantry.");
        assertEquals(List.of(
                new AddPantryItemViewModel.State(false, "Expiry date cannot be in the past."),
                new AddPantryItemViewModel.State(true, ""),
                duplicate), outcomes);
        assertEquals(duplicate, model.getState());

        final Pantry reloaded = new FilePantryDataAccessObject(file).loadPantry();
        assertEquals(1, reloaded.sortedByExpiry().size());
        final PantryItem item = reloaded.find(IngredientName.fromRawName("Fresh Milk")).orElseThrow();
        assertEquals(expiry, item.getExpiryDate());
        assertEquals(StockLevel.ENOUGH, item.getStockLevel());
    }
}

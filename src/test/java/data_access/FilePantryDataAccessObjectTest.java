package data_access;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import entity.IngredientName;
import entity.Pantry;
import entity.PantryItem;
import entity.StockLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_pantry_item.AddPantryItemInputData;
import use_case.add_pantry_item.AddPantryItemInteractor;
import use_case.add_pantry_item.AddPantryItemOutputBoundary;
import use_case.add_pantry_item.AddPantryItemOutputData;
import use_case.remove_pantry_item.RemovePantryItemInputData;
import use_case.remove_pantry_item.RemovePantryItemInteractor;
import use_case.remove_pantry_item.RemovePantryItemOutputBoundary;
import use_case.remove_pantry_item.RemovePantryItemOutputData;
import use_case.update_stock_level.UpdateStockLevelInputData;
import use_case.update_stock_level.UpdateStockLevelInteractor;
import use_case.update_stock_level.UpdateStockLevelOutputBoundary;
import use_case.update_stock_level.UpdateStockLevelOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePantryDataAccessObjectTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-11-23T12:00:00Z"), ZoneOffset.UTC);

    @TempDir
    private Path tempDirectory;

    @Test
    void createsMissingFileAndLoadsEmptyPantry() {
        final Path filePath = tempDirectory.resolve("nested/pantry.json");

        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);

        assertTrue(Files.exists(filePath));
        assertTrue(dataAccess.loadPantry().sortedByExpiry().isEmpty());
    }

    @Test
    void savesAndLoadsEveryPantryItemField() {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final FilePantryDataAccessObject writer =
                new FilePantryDataAccessObject(filePath);
        final Pantry pantry = new Pantry();
        pantry.add(item("Chicken_Breast", LocalDate.of(2026, 11, 21), StockLevel.LOW));
        pantry.add(item("Garlic", null, StockLevel.ENOUGH));

        writer.savePantry(pantry);

        final FilePantryDataAccessObject reader =
                new FilePantryDataAccessObject(filePath);
        final Pantry loaded = reader.loadPantry();
        final PantryItem chicken = loaded.find(
                IngredientName.fromRawName("chicken breast")).orElseThrow();
        final PantryItem garlic = loaded.find(
                IngredientName.fromRawName("garlic")).orElseThrow();

        assertEquals("Chicken_Breast", chicken.getName().getDisplayName());
        assertEquals(LocalDate.of(2026, 11, 21), chicken.getExpiryDate());
        assertEquals(StockLevel.LOW, chicken.getStockLevel());
        assertNull(garlic.getExpiryDate());
        assertEquals(StockLevel.ENOUGH, garlic.getStockLevel());
        assertEquals(2, loaded.sortedByExpiry().size());
    }

    @Test
    void pantryReaderReturnsPersistedPantry() {
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(tempDirectory.resolve("pantry.json"));
        final Pantry pantry = new Pantry();
        pantry.add(item("Onion", null, StockLevel.LOW));
        dataAccess.savePantry(pantry);

        final Pantry loaded = dataAccess.getPantry();

        assertFalse(loaded.sortedByExpiry().isEmpty());
        assertEquals(StockLevel.LOW, loaded.find(
                IngredientName.fromRawName("onion")).orElseThrow().getStockLevel());
    }

    @Test
    void blankFileLoadsAsEmptyPantry() throws IOException {
        final Path filePath = tempDirectory.resolve("pantry.json");
        Files.writeString(filePath, "   ", StandardCharsets.UTF_8);

        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);

        assertTrue(dataAccess.loadPantry().sortedByExpiry().isEmpty());
    }

    @Test
    void rejectsMalformedPantryFile() throws IOException {
        final Path filePath = tempDirectory.resolve("pantry.json");
        Files.writeString(filePath, "{not valid json", StandardCharsets.UTF_8);
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);

        assertThrows(IllegalStateException.class, dataAccess::loadPantry);
    }

    @Test
    void rejectsPantryFileWithWrongItemsType() throws IOException {
        final Path filePath = tempDirectory.resolve("pantry.json");
        Files.writeString(filePath, "{\"items\": \"not an array\"}", StandardCharsets.UTF_8);
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);

        assertThrows(IllegalStateException.class, dataAccess::loadPantry);
    }

    @Test
    void rejectsNullPantryOnSave() {
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(tempDirectory.resolve("pantry.json"));

        assertThrows(NullPointerException.class, () -> dataAccess.savePantry(null));
    }

    @Test
    void updateStockLevelUseCasePersistsThroughFileDao() {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);
        final Pantry pantry = new Pantry();
        pantry.add(item("Milk", null, StockLevel.ENOUGH));
        dataAccess.savePantry(pantry);
        final RecordingPresenter presenter = new RecordingPresenter();
        final UpdateStockLevelInteractor interactor =
                new UpdateStockLevelInteractor(dataAccess, presenter);

        interactor.execute(new UpdateStockLevelInputData("milk", StockLevel.LOW));

        final Pantry reloaded = new FilePantryDataAccessObject(filePath).loadPantry();
        assertFalse(presenter.outputData.isUseCaseFailed());
        assertEquals(StockLevel.LOW, reloaded.find(
                IngredientName.fromRawName("Milk")).orElseThrow().getStockLevel());
    }

    @Test
    void addPantryItemUseCasePersistsThroughFileDao() {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final FilePantryDataAccessObject dataAccess =
                new FilePantryDataAccessObject(filePath);
        final AddRecordingPresenter presenter = new AddRecordingPresenter();
        final IngredientName known = IngredientName.fromRawName("Fresh Milk");
        final AddPantryItemInteractor interactor =
                new AddPantryItemInteractor(dataAccess, known::equals, presenter, FIXED_CLOCK);
        final LocalDate expiryDate = LocalDate.of(2026, 11, 30);

        interactor.execute(new AddPantryItemInputData("Fresh Milk", expiryDate));

        final Pantry reloaded = new FilePantryDataAccessObject(filePath).loadPantry();
        final PantryItem savedItem = reloaded.find(
                IngredientName.fromRawName("fresh milk")).orElseThrow();
        assertFalse(presenter.outputData.isUseCaseFailed());
        assertEquals("Fresh Milk", savedItem.getName().getDisplayName());
        assertEquals(expiryDate, savedItem.getExpiryDate());
        assertEquals(StockLevel.ENOUGH, savedItem.getStockLevel());
    }

    @Test
    void removePantryItemPersistsOnlyTheRequestedRemoval() {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final FilePantryDataAccessObject dataAccess = new FilePantryDataAccessObject(filePath);
        final Pantry pantry = new Pantry();
        pantry.add(item("Chicken Breast", null, StockLevel.LOW));
        pantry.add(item("Garlic", null, StockLevel.ENOUGH));
        dataAccess.savePantry(pantry);
        final RemoveRecordingPresenter presenter = new RemoveRecordingPresenter();
        final RemovePantryItemInteractor interactor =
                new RemovePantryItemInteractor(dataAccess, presenter);

        interactor.execute(new RemovePantryItemInputData("  chicken_breast  "));

        final Pantry reloaded = new FilePantryDataAccessObject(filePath).loadPantry();
        assertTrue(presenter.succeeded);
        assertFalse(presenter.outputData.isUseCaseFailed());
        assertEquals("Chicken Breast", presenter.outputData.getIngredientName());
        assertEquals("chicken breast", presenter.outputData.getIngredientKey());
        assertEquals("", presenter.outputData.getMessage());
        assertTrue(reloaded.find(IngredientName.fromRawName("Chicken Breast")).isEmpty());
        assertEquals(1, reloaded.sortedByExpiry().size());
        assertEquals(StockLevel.ENOUGH, reloaded.find(
                IngredientName.fromRawName("Garlic")).orElseThrow().getStockLevel());
    }

    @Test
    void removePantryItemRejectsInvalidOrMissingNamesWithoutWriting() throws IOException {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final String original = "{\"items\": []}\n";
        Files.writeString(filePath, original, StandardCharsets.UTF_8);
        final FilePantryDataAccessObject dataAccess = new FilePantryDataAccessObject(filePath);
        final RemoveRecordingPresenter presenter = new RemoveRecordingPresenter();
        final RemovePantryItemInteractor interactor =
                new RemovePantryItemInteractor(dataAccess, presenter);

        interactor.execute(null);
        assertEquals("Ingredient name is required.", presenter.outputData.getMessage());
        interactor.execute(new RemovePantryItemInputData(" _ "));
        assertEquals("Ingredient name is required.", presenter.outputData.getMessage());
        interactor.execute(new RemovePantryItemInputData("Garlic"));
        assertEquals("Ingredient is not in the pantry.", presenter.outputData.getMessage());

        assertFalse(presenter.succeeded);
        assertTrue(presenter.outputData.isUseCaseFailed());
        assertNull(presenter.outputData.getIngredientName());
        assertNull(presenter.outputData.getIngredientKey());
        assertEquals(original, Files.readString(filePath, StandardCharsets.UTF_8));
    }

    @Test
    void removePantryItemReportsUnreadableInventoryWithoutOverwritingIt() throws IOException {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final String corruptedInventory = "{";
        Files.writeString(filePath, corruptedInventory, StandardCharsets.UTF_8);
        final RemoveRecordingPresenter presenter = new RemoveRecordingPresenter();
        final RemovePantryItemInteractor interactor = new RemovePantryItemInteractor(
                new FilePantryDataAccessObject(filePath), presenter);

        interactor.execute(new RemovePantryItemInputData("Garlic"));

        assertFalse(presenter.succeeded);
        assertTrue(presenter.outputData.isUseCaseFailed());
        assertEquals("Could not load the fridge inventory.", presenter.outputData.getMessage());
        assertEquals(corruptedInventory, Files.readString(filePath, StandardCharsets.UTF_8));
    }

    @Test
    void removePantryItemReportsSaveFailureWithoutAnnouncingRemoval() {
        final Path filePath = tempDirectory.resolve("pantry.json");
        final FilePantryDataAccessObject original = new FilePantryDataAccessObject(filePath);
        final Pantry inventory = new Pantry();
        inventory.add(item("Garlic", null, StockLevel.ENOUGH));
        original.savePantry(inventory);
        final FilePantryDataAccessObject failingSave = new FilePantryDataAccessObject(filePath) {
            @Override
            public void savePantry(Pantry pantry) {
                throw new IllegalStateException("Could not write pantry file");
            }
        };
        final RemoveRecordingPresenter presenter = new RemoveRecordingPresenter();
        final RemovePantryItemInteractor interactor = new RemovePantryItemInteractor(
                failingSave, presenter);

        interactor.execute(new RemovePantryItemInputData("Garlic"));

        assertFalse(presenter.succeeded);
        assertTrue(presenter.outputData.isUseCaseFailed());
        assertEquals("Could not save the fridge inventory.", presenter.outputData.getMessage());
        assertTrue(original.loadPantry().find(IngredientName.fromRawName("Garlic")).isPresent());
    }

    private PantryItem item(String name, LocalDate expiryDate, StockLevel stockLevel) {
        return new PantryItem(IngredientName.fromRawName(name), expiryDate, stockLevel);
    }

    private static final class RecordingPresenter implements UpdateStockLevelOutputBoundary {
        private UpdateStockLevelOutputData outputData;

        @Override
        public void prepareSuccessView(UpdateStockLevelOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(UpdateStockLevelOutputData outputData) {
            this.outputData = outputData;
        }
    }

    private static final class AddRecordingPresenter implements AddPantryItemOutputBoundary {
        private AddPantryItemOutputData outputData;

        @Override
        public void prepareSuccessView(AddPantryItemOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(AddPantryItemOutputData outputData) {
            this.outputData = outputData;
        }
    }

    private static final class RemoveRecordingPresenter implements RemovePantryItemOutputBoundary {
        private boolean succeeded;
        private RemovePantryItemOutputData outputData;

        @Override
        public void prepareSuccessView(RemovePantryItemOutputData outputData) {
            succeeded = true;
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(RemovePantryItemOutputData outputData) {
            this.outputData = outputData;
        }
    }
}

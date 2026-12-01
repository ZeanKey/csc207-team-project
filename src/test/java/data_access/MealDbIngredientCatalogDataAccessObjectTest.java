package data_access;

import entity.IngredientName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.add_pantry_item.FridgeIngredientCatalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealDbIngredientCatalogDataAccessObjectTest {
    private static final String RESPONSE = """
            {"meals": [
                {"strIngredient": "Tomato Paste"},
                {"strIngredient": "Tomatoes"},
                {"strIngredient": "Milk"},
                {"strIngredient": "Milk"},
                {"strIngredient": "___"},
                {"strIngredient": null}
            ]}
            """;

    @TempDir
    Path folder;

    @Test
    void usesFetchedNamesForSuggestionsAndMembershipAndReopensOffline() throws IOException {
        final Path cache = folder.resolve("cache/ingredients.json");
        final AtomicInteger fetches = new AtomicInteger();
        final MealDbIngredientCatalogDataAccessObject loader =
                new MealDbIngredientCatalogDataAccessObject(cache, () -> {
                    fetches.incrementAndGet();
                    return RESPONSE;
                });

        final FridgeIngredientCatalog catalog = loader.load();
        assertEquals(List.of("Tomato Paste", "Tomatoes"), catalog.suggest(" ToM "));
        assertEquals(List.of("Milk"), catalog.suggest("mil"));
        assertTrue(catalog.contains(IngredientName.fromRawName("tomato")));
        assertFalse(catalog.contains(IngredientName.fromRawName("Chopped Tomatoes")));
        assertSame(catalog, loader.load());
        assertEquals(1, fetches.get());

        final MealDbIngredientCatalogDataAccessObject offline =
                new MealDbIngredientCatalogDataAccessObject(cache, () -> {
                    throw new IOException("Offline");
                });
        assertTrue(offline.load().contains(IngredientName.fromRawName("Tomato")));
        assertEquals(List.of("Tomatoes"), offline.load().suggest("TOMATOES"));
    }

    @Test
    void replacesACorruptCacheAfterAUsableResponseArrives() throws IOException {
        final Path cache = folder.resolve("ingredients.json");
        Files.writeString(cache, "partial write");
        final AtomicInteger fetches = new AtomicInteger();
        final MealDbIngredientCatalogDataAccessObject loader =
                new MealDbIngredientCatalogDataAccessObject(cache, () ->
                        fetches.incrementAndGet() == 1 ? "{\"meals\":null}" : RESPONSE);

        assertThrows(IOException.class, loader::load);
        assertEquals("partial write", Files.readString(cache));

        assertEquals(List.of("Milk"), loader.load().suggest("milk"));
        assertEquals(RESPONSE, Files.readString(cache));
    }
}

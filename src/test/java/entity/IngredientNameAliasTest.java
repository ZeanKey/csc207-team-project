package entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IngredientNameAliasTest {
    private static final Map<String, String> ALIASES = Map.of(
            "Tomatoes", "Tomato",
            "Tinned Tomatos", "Canned Tomatoes",
            "Chicken Breasts", "Chicken Breast");

    @BeforeEach
    void installTestAliases() {
        IngredientName.resetAliases();
        IngredientName.installAliases(ALIASES);
    }

    @AfterEach
    void removeAliases() {
        IngredientName.resetAliases();
    }

    @Test
    void aliasesOfTheSameIngredientAreEqual() {
        IngredientName plural = IngredientName.fromRawName("Tomatoes");
        IngredientName singular = IngredientName.fromRawName("tomato");

        assertEquals(singular, plural);
        assertEquals(singular.hashCode(), plural.hashCode());
        assertEquals("tomato", plural.getKey());
        assertEquals("Tomatoes", plural.getDisplayName());
        assertEquals(IngredientName.fromRawName("Canned Tomatoes"),
                IngredientName.fromRawName("Tinned_Tomatos"));
    }

    @Test
    void relatedIngredientsAreNotMerged() {
        assertNotEquals(IngredientName.fromRawName("Tomato"),
                IngredientName.fromRawName("Chopped Tomatoes"));
        assertNotEquals(IngredientName.fromRawName("Chicken"),
                IngredientName.fromRawName("Chicken Breasts"));
    }

    @Test
    void withoutAliasesOnlySpellingIsNormalized() {
        IngredientName.resetAliases();

        assertTrue(IngredientName.aliases().isEmpty());
        assertNotEquals(IngredientName.fromRawName("Tomato"), IngredientName.fromRawName("Tomatoes"));
    }

    @Test
    void installingTheSameTableAgainDoesNothingButADifferentOneFails() {
        Map<String, String> installed = IngredientName.aliases();

        IngredientName.installAliases(Map.of("TOMATOES", "tomato", "Tinned_Tomatos", "Canned Tomatoes",
                "chicken breasts", "chicken breast"));

        assertSame(installed, IngredientName.aliases());
        assertThrows(IllegalStateException.class,
                () -> IngredientName.installAliases(Map.of("Eggs", "Egg")));
    }

    @Test
    void tableIsNormalized() {
        assertEquals(Map.of("tomatoes", "tomato", "tinned tomatos", "canned tomatoes",
                "chicken breasts", "chicken breast"), IngredientName.aliases());
    }

    @Test
    void unusableTablesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> IngredientName.toAliasTable(Map.of(" _ ", "Egg")));
        assertThrows(IllegalArgumentException.class, () -> IngredientName.toAliasTable(Map.of("Eggs", " ")));
        assertThrows(IllegalArgumentException.class, () -> IngredientName.toAliasTable(Map.of("Egg", "EGG")));
        assertThrows(IllegalArgumentException.class,
                () -> IngredientName.toAliasTable(Map.of("Tinned Tomatos", "Tomatoes", "Tomatoes", "Tomato")));
        Map<String, String> conflicting = new LinkedHashMap<>();
        conflicting.put("Eggs", "Egg");
        conflicting.put("EGGS", "Egg Yolk");
        assertThrows(IllegalArgumentException.class, () -> IngredientName.toAliasTable(conflicting));
        Map<String, String> repeated = new LinkedHashMap<>();
        repeated.put("Eggs", "Egg");
        repeated.put("EGGS", "egg");
        assertEquals(Map.of("eggs", "egg"), IngredientName.toAliasTable(repeated));
    }
}

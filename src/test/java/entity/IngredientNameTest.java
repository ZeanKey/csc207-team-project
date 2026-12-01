package entity;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IngredientNameTest {

    @Test
    void normalizesNameForComparisonTest() {
        IngredientName ingredient = IngredientName.fromRawName("  Chicken__Breast \t");

        assertEquals("chicken breast", ingredient.getKey());
        assertEquals("Chicken__Breast", ingredient.getDisplayName());
        assertEquals("Chicken__Breast", ingredient.toString());
    }

    @Test
    void normalizedNamesAreEqualTest() {
        IngredientName first = IngredientName.fromRawName("Chicken_Breast");
        IngredientName second = IngredientName.fromRawName("  chicken   breast  ");
        IngredientName third = IngredientName.fromRawName("CHICKEN BREAST");

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(second, third);
        assertEquals(first, third);
        assertEquals(first.hashCode(), second.hashCode());

        Set<IngredientName> ingredients = new HashSet<>();
        ingredients.add(first);
        assertTrue(ingredients.contains(second));
    }

    @Test
    void differentNamesAreNotEqualTest() {
        IngredientName ingredient = IngredientName.fromRawName("Chicken Breast");

        assertNotEquals(ingredient, IngredientName.fromRawName("Chicken Thigh"));
        assertNotEquals("chicken breast", ingredient);
        assertNotEquals(null, ingredient);
        assertEquals(ingredient, ingredient);
    }

    @Test
    void rejectsNullNameTest() {
        assertThrows(IllegalArgumentException.class, () -> IngredientName.fromRawName(null));
    }

    @Test
    void rejectsBlankNameTest() {
        assertThrows(IllegalArgumentException.class, () -> IngredientName.fromRawName(""));
        assertThrows(IllegalArgumentException.class, () -> IngredientName.fromRawName(" \t\n "));
        assertThrows(IllegalArgumentException.class, () -> IngredientName.fromRawName(" _ _ "));
    }

    @Test
    void normalizationDoesNotDependOnDefaultLocaleTest() {
        Locale previousLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"));
            IngredientName ingredient = IngredientName.fromRawName("ICEBERG LETTUCE");

            assertEquals("iceberg lettuce", ingredient.getKey());
            assertEquals(ingredient, IngredientName.fromRawName("iceberg lettuce"));
        }
        finally {
            Locale.setDefault(previousLocale);
        }
    }

    @Test
    void aliasesOfTheSameIngredientAreEqualTest() {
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
    void relatedIngredientsAreNotMergedTest() {
        assertNotEquals(IngredientName.fromRawName("Tomato"),
                IngredientName.fromRawName("Chopped Tomatoes"));
        assertNotEquals(IngredientName.fromRawName("Chicken"),
                IngredientName.fromRawName("Chicken Breasts"));
        assertNotEquals(IngredientName.fromRawName("Tomato"), "tomato");
    }

    @Test
    void aliasTableIsNormalizedAndHasNoChainsTest() {
        for (Map.Entry<String, String> alias : IngredientName.aliases().entrySet()) {
            assertEquals(alias.getKey(), alias.getKey().trim().toLowerCase(Locale.ROOT));
            assertFalse(IngredientName.aliases().containsKey(alias.getValue()),
                    alias.getValue() + " is both a canonical name and an alias");
            assertEquals(alias.getValue(), IngredientName.fromRawName(alias.getValue()).getKey());
            assertEquals(alias.getValue(), IngredientName.fromRawName(alias.getKey()).getKey());
        }
    }

    @Test
    void parsesAliasLinesIgnoringCommentsAndSpellingTest() {
        Map<String, String> table = IngredientName.parseAliases(List.of(
                "# comment", "", "  Tinned_Tomatos  =  Canned Tomatoes ", "Eggs=Egg"));

        assertEquals(Map.of("tinned tomatos", "canned tomatoes", "eggs", "egg"), table);
    }

    @Test
    void rejectsMalformedAliasLinesTest() {
        assertThrows(IllegalStateException.class, () -> IngredientName.parseAliases(List.of("Eggs Egg")));
        assertThrows(IllegalStateException.class, () -> IngredientName.parseAliases(List.of(" = Egg")));
        assertThrows(IllegalStateException.class, () -> IngredientName.parseAliases(List.of("Eggs = ")));
        assertThrows(IllegalStateException.class, () -> IngredientName.parseAliases(List.of("Egg = egg")));
        assertThrows(IllegalStateException.class,
                () -> IngredientName.parseAliases(List.of("Eggs = Egg", "EGGS = Egg")));
        assertThrows(IllegalStateException.class,
                () -> IngredientName.parseAliases(List.of("Tinned Tomatos = Tomatoes", "Tomatoes = Tomato")));
    }

    @Test
    void missingAliasFileIsReportedTest() {
        assertThrows(IllegalStateException.class, () -> IngredientName.loadAliases("/missing_aliases.txt"));
        assertEquals(IngredientName.aliases(), IngredientName.loadAliases(IngredientName.ALIAS_FILE));
    }

    @Test
    void unreadableAliasFileIsReportedTest() {
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk error");
            }
        };

        assertThrows(UncheckedIOException.class, () -> IngredientName.readAliases(broken, "broken"));
    }
}

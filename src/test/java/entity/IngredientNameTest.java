package entity;

import java.util.HashSet;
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
    void isValidMatchesWhatFromRawNameAcceptsTest() {
        assertTrue(IngredientName.isValid("Chicken Breast"));
        assertTrue(IngredientName.isValid("  garlic_ "));
        assertFalse(IngredientName.isValid(null));
        assertFalse(IngredientName.isValid(""));
        assertFalse(IngredientName.isValid(" \t\n "));
        assertFalse(IngredientName.isValid(" _ _ "));

        for (String raw : new String[] {"Chicken Breast", "  garlic_ ", "", " _ _ "}) {
            boolean accepted;
            try {
                IngredientName.fromRawName(raw);
                accepted = true;
            }
            catch (IllegalArgumentException exception) {
                accepted = false;
            }
            assertEquals(accepted, IngredientName.isValid(raw), raw);
        }
    }
}

package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RecipeIngredientTest {
    private final RecipeIngredient garlic =
            new RecipeIngredient(IngredientName.fromRawName("Garlic"), "1 clove");

    @Test
    void sameNameAndMeasureAreEqual() {
        RecipeIngredient other = new RecipeIngredient(IngredientName.fromRawName(" garlic "), "1 clove");

        assertEquals(garlic, garlic);
        assertEquals(garlic, other);
        assertEquals(garlic.hashCode(), other.hashCode());
        assertEquals("1 clove", garlic.getMeasureDescription());
        assertEquals("Garlic", garlic.getDisplayName());
    }

    @Test
    void differentNameOrMeasureAreNotEqual() {
        assertNotEquals(garlic, new RecipeIngredient(IngredientName.fromRawName("Onion"), "1 clove"));
        assertNotEquals(garlic, new RecipeIngredient(IngredientName.fromRawName("Garlic"), "2 cloves"));
        assertNotEquals(garlic, null);
        assertNotEquals(garlic, "Garlic");
    }
}

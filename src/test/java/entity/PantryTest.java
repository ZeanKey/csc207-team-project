package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PantryTest {
    @Test
    void rejectsRemovingAnAbsentIngredient() {
        final Pantry pantry = new Pantry();
        final IngredientName missing = IngredientName.fromRawName("Garlic");

        assertThrows(IllegalArgumentException.class, () -> pantry.remove(missing));
    }
}

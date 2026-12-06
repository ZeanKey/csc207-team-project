package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PantryItemTest {
    @Test
    void rejectsANegativeExpiryWindow() {
        final LocalDate today = LocalDate.of(2026, 12, 5);
        final PantryItem item = new PantryItem(
                IngredientName.fromRawName("Garlic"), today.plusDays(2), StockLevel.ENOUGH);

        assertThrows(IllegalArgumentException.class, () -> item.expiresWithin(today, -1));
    }
}

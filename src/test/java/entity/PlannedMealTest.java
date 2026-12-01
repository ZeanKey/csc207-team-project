package entity;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlannedMealTest {

    @Test
    void copiesIngredientsAndMarksCookedOnce() {
        RecipeIngredient garlic =
                new RecipeIngredient(IngredientName.fromRawName("Garlic"), "1 clove");
        PlannedMeal meal = new PlannedMeal("1", "Pasta", List.of(garlic));

        assertEquals("1", meal.getRecipeId());
        assertEquals("Pasta", meal.getRecipeName());
        assertEquals(1, meal.getIngredients().size());
        assertEquals("Garlic", meal.getIngredients().get(0).getName().getDisplayName());
        assertFalse(meal.isCooked());

        meal.markCooked();
        assertTrue(meal.isCooked());
        assertThrows(IllegalStateException.class, meal::markCooked);
        assertThrows(UnsupportedOperationException.class,
                () -> meal.getIngredients().add(garlic));
    }

    @Test
    void rejectsNullConstructionArgs() {
        assertThrows(IllegalArgumentException.class,
                () -> new PlannedMeal(null, "Pasta", List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new PlannedMeal("1", null, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new PlannedMeal("1", "Pasta", null));
    }

    private static final URI PICTURE = URI.create("https://example.com/pasta.jpg");

    private static RecipeIngredient ingredient(String name, String measure) {
        return new RecipeIngredient(IngredientName.fromRawName(name), measure);
    }

    private static PlannedMeal fullMeal() {
        return new PlannedMeal("meal:1", "Pasta", "Vegetarian", "Italian", "Boil.", PICTURE,
                List.of(ingredient("Garlic", "1 clove")));
    }

    @Test
    void threeArgumentConstructorLeavesDetailsEmpty() {
        PlannedMeal meal = new PlannedMeal("1", "Pasta", List.of());

        assertNull(meal.getCategory());
        assertNull(meal.getArea());
        assertNull(meal.getInstructions());
        assertNull(meal.getThumbnail());
    }

    @Test
    void fromRecipeCopiesEveryDetail() {
        Recipe recipe = new Recipe("meal:1", "Pasta", "Vegetarian", "Italian", "Boil.", PICTURE,
                List.of(ingredient("Garlic", "1 clove")));

        PlannedMeal meal = PlannedMeal.fromRecipe(recipe);

        assertEquals("meal:1", meal.getRecipeId());
        assertEquals("Pasta", meal.getRecipeName());
        assertEquals("Vegetarian", meal.getCategory());
        assertEquals("Italian", meal.getArea());
        assertEquals("Boil.", meal.getInstructions());
        assertEquals(PICTURE, meal.getThumbnail());
        assertEquals(List.of(ingredient("Garlic", "1 clove")), meal.getIngredients());
        assertFalse(meal.isCooked());
        assertEquals(fullMeal(), meal);
        assertThrows(IllegalArgumentException.class, () -> PlannedMeal.fromRecipe(null));
    }

    @Test
    void copyKeepsEveryFieldAndIsIndependent() {
        PlannedMeal meal = fullMeal();
        meal.markCooked();

        PlannedMeal copy = meal.copy();

        assertNotSame(meal, copy);
        assertEquals(meal, copy);
        assertTrue(copy.isCooked());
        assertEquals(PICTURE, copy.getThumbnail());
        assertEquals("Boil.", copy.getInstructions());

        PlannedMeal uncooked = fullMeal();
        PlannedMeal uncookedCopy = uncooked.copy();
        uncookedCopy.markCooked();
        assertFalse(uncooked.isCooked());
    }

    @Test
    void equalMealsHaveEqualHashCodes() {
        PlannedMeal meal = fullMeal();

        assertEquals(meal, meal);
        assertEquals(fullMeal(), meal);
        assertEquals(fullMeal().hashCode(), meal.hashCode());
        assertNotEquals(meal, null);
        assertNotEquals(meal, "Pasta");
    }

    @Test
    void anyDifferentFieldMakesMealsDifferent() {
        PlannedMeal meal = fullMeal();
        List<RecipeIngredient> garlic = List.of(ingredient("Garlic", "1 clove"));

        assertNotEquals(meal, new PlannedMeal("meal:2", "Pasta", "Vegetarian", "Italian",
                "Boil.", PICTURE, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Soup", "Vegetarian", "Italian",
                "Boil.", PICTURE, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Pasta", null, "Italian",
                "Boil.", PICTURE, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Pasta", "Vegetarian", null,
                "Boil.", PICTURE, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Pasta", "Vegetarian", "Italian",
                "Bake.", PICTURE, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Pasta", "Vegetarian", "Italian",
                "Boil.", null, garlic));
        assertNotEquals(meal, new PlannedMeal("meal:1", "Pasta", "Vegetarian", "Italian",
                "Boil.", PICTURE, List.of(ingredient("Garlic", "2 cloves"))));
        PlannedMeal cooked = fullMeal();
        cooked.markCooked();
        assertNotEquals(meal, cooked);
    }

    @Test
    void restoreRebuildsASavedMealIncludingCooked() {
        List<RecipeIngredient> garlic = List.of(ingredient("Garlic", "1 clove"));

        PlannedMeal cooked = PlannedMeal.restore("meal:1", "Pasta", "Vegetarian", "Italian",
                "Boil.", PICTURE, garlic, true);
        PlannedMeal uncooked = PlannedMeal.restore("meal:1", "Pasta", null, null, null, null,
                garlic, false);

        assertTrue(cooked.isCooked());
        assertEquals("Boil.", cooked.getInstructions());
        PlannedMeal expected = fullMeal();
        expected.markCooked();
        assertEquals(expected, cooked);
        assertFalse(uncooked.isCooked());
        assertNull(uncooked.getThumbnail());
        assertThrows(IllegalStateException.class, cooked::markCooked);
        assertThrows(IllegalArgumentException.class,
                () -> PlannedMeal.restore(null, "Pasta", null, null, null, null, garlic, false));
    }
}

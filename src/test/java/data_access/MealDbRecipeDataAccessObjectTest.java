package data_access;

import entity.Recipe;
import org.junit.jupiter.api.Test;
import use_case.search_recipes.RecipeSearchResult;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealDbRecipeDataAccessObjectTest {
    private static final String FULL = """
            {"meals":[{"idMeal":"52771","strMeal":"Pasta", "strCategory":"Vegetarian",
            "strArea":"Italian", "strInstructions":"Cook", "strMealThumb":"https://example.com/a.jpg",
            "strIngredient1":"Garlic", "strMeasure1":"2 cloves"}]}
            """;
    private static final String FILTERED = """
            {"meals":[{"strMeal":"Pasta","strMealThumb":"https://example.com/a.jpg","idMeal":"52771"},
            {"strMeal":"Soup","strMealThumb":"https://example.com/b.jpg","idMeal":"52772"}]}
            """;

    @Test
    void nameSearchEncodesKeywordAndMapsResult() throws IOException {
        List<URI> requests = new ArrayList<>();
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri -> {
            requests.add(uri);
            return FULL;
        });

        RecipeSearchResult result = dao.searchByName("pasta & sauce").get(0);

        assertEquals(1, requests.size());
        assertTrue(requests.get(0).toString().endsWith("search.php?s=pasta+%26+sauce"));
        assertEquals("meal:52771", result.getId());
        assertEquals("Pasta", result.getName());
        assertEquals(URI.create("https://example.com/a.jpg"), result.getThumbnail());
    }

    @Test
    void ingredientSearchMakesOneRequestAndDoesNotLoadDetails() throws IOException {
        List<URI> requests = new ArrayList<>();
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri -> {
            requests.add(uri);
            return FILTERED;
        });

        List<RecipeSearchResult> results = dao.searchByIngredient(" chicken  breast ");

        assertEquals(1, requests.size());
        assertTrue(requests.get(0).toString().endsWith("filter.php?i=chicken_breast"));
        assertEquals(2, results.size());
        assertEquals("meal:52771", results.get(0).getId());
        assertEquals("Pasta", results.get(0).getName());
        assertEquals("meal:52772", results.get(1).getId());
        assertEquals(URI.create("https://example.com/b.jpg"), results.get(1).getThumbnail());
    }

    @Test
    void noResultsAndMissingThumbnailAreHandled() throws IOException {
        MealDbRecipeDataAccessObject empty = new MealDbRecipeDataAccessObject(uri -> "{\"meals\":null}");
        assertTrue(empty.searchByName("unknown").isEmpty());
        assertTrue(empty.searchByIngredient("unknown").isEmpty());

        MealDbRecipeDataAccessObject noPicture = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Soup\",\"strMealThumb\":null},"
                        + "{\"idMeal\":\"2\",\"strMeal\":\"Bread\",\"strMealThumb\":\" \"},"
                        + "{\"idMeal\":\"3\",\"strMeal\":\"Rice\"}]}");
        for (RecipeSearchResult result : noPicture.searchByName("soup")) {
            assertNull(result.getThumbnail());
        }
    }

    @Test
    void resultWithoutIdOrNameIsReportedAsFailure() {
        MealDbRecipeDataAccessObject noId = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"strMeal\":\"Soup\"}]}");
        assertThrows(IOException.class, () -> noId.searchByIngredient("garlic"));

        MealDbRecipeDataAccessObject blankName = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\" \"}]}");
        assertThrows(IOException.class, () -> blankName.searchByName("soup"));
    }

    @Test
    void transportFailureIsPropagated() {
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri -> {
            throw new IOException("network unavailable");
        });
        IOException exception = assertThrows(IOException.class, () -> dao.searchByName("soup"));
        assertEquals("network unavailable", exception.getMessage());
    }

    @Test
    void malformedResponseIsReportedAsFailure() {
        MealDbRecipeDataAccessObject notJson = new MealDbRecipeDataAccessObject(uri -> "not json");
        assertThrows(IOException.class, () -> notJson.searchByName("soup"));

        MealDbRecipeDataAccessObject noMeals = new MealDbRecipeDataAccessObject(uri -> "{}");
        assertThrows(IOException.class, () -> noMeals.searchByName("soup"));

        MealDbRecipeDataAccessObject badThumbnail = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Soup\",\"strMealThumb\":\"bad uri\"}]}");
        assertThrows(IOException.class, () -> badThumbnail.searchByName("soup"));
    }

    @Test
    void lookupLoadsFullDetailsInOneRequest() throws IOException {
        List<URI> requests = new ArrayList<>();
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri -> {
            requests.add(uri);
            return FULL.replace("\"strMeasure1\":\"2 cloves\"",
                    "\"strMeasure1\":\" 2 cloves \", \"strIngredient2\":\"Salt\", \"strMeasure2\":null,"
                            + " \"strIngredient3\":\" \", \"strIngredient4\":null");
        });

        Recipe recipe = dao.findById("meal:52771").orElseThrow();

        assertEquals(1, requests.size());
        assertTrue(requests.get(0).toString().endsWith("lookup.php?i=52771"));
        assertEquals("meal:52771", recipe.getId());
        assertEquals("Pasta", recipe.getName());
        assertEquals("Vegetarian", recipe.getCategory());
        assertEquals("Italian", recipe.getArea());
        assertEquals("Cook", recipe.getInstruction());
        assertEquals(URI.create("https://example.com/a.jpg"), recipe.getThumbnail());
        assertEquals(2, recipe.getIngredients().size());
        assertEquals("Garlic", recipe.getIngredients().get(0).getDisplayName());
        assertEquals("2 cloves", recipe.getIngredients().get(0).getMeasureDescription());
        assertEquals("", recipe.getIngredients().get(1).getMeasureDescription());
    }

    @Test
    void lookupWithoutOptionalDetailsLeavesThemEmpty() throws IOException {
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Soup\"}]}");

        Recipe recipe = dao.findById("meal:1").orElseThrow();

        assertNull(recipe.getCategory());
        assertNull(recipe.getInstruction());
        assertNull(recipe.getThumbnail());
        assertTrue(recipe.getIngredients().isEmpty());
    }

    @Test
    void lookupOfUnknownOrForeignIdIsEmpty() throws IOException {
        List<URI> requests = new ArrayList<>();
        MealDbRecipeDataAccessObject dao = new MealDbRecipeDataAccessObject(uri -> {
            requests.add(uri);
            return "{\"meals\":null}";
        });

        assertFalse(dao.findById("meal:404").isPresent());
        assertFalse(dao.findById("local:1").isPresent());
        assertFalse(dao.findById("meal:").isPresent());
        assertEquals(1, requests.size());
    }

    @Test
    void lookupWithBadDataIsReportedAsFailure() {
        MealDbRecipeDataAccessObject otherId = new MealDbRecipeDataAccessObject(uri -> FULL);
        assertThrows(IOException.class, () -> otherId.findById("meal:1"));

        MealDbRecipeDataAccessObject notAnObject = new MealDbRecipeDataAccessObject(uri -> "{\"meals\":[1]}");
        assertThrows(IOException.class, () -> notAnObject.findById("meal:1"));

        MealDbRecipeDataAccessObject badThumbnail = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Soup\",\"strMealThumb\":\"bad uri\"}]}");
        assertThrows(IOException.class, () -> badThumbnail.findById("meal:1"));

        MealDbRecipeDataAccessObject noName = new MealDbRecipeDataAccessObject(uri ->
                "{\"meals\":[{\"idMeal\":\"1\"}]}");
        assertThrows(IOException.class, () -> noName.findById("meal:1"));
    }
}

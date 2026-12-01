package data_access;

import org.junit.jupiter.api.Test;
import use_case.search_recipes.RecipeSearchResult;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}

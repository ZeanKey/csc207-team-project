package data_access;

import entity.IngredientName;
import entity.Recipe;
import entity.RecipeIngredient;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.search_recipes.RecipeSearchResult;
import use_case.search_recipes.SearchRecipesDataAccessInterface;
import use_case.view_recipe.ViewRecipeDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Reads recipes from TheMealDB's v1 API. Searches return one lightweight
 * result per match; full details are loaded only by identifier.
 */
public final class MealDbRecipeDataAccessObject
        implements SearchRecipesDataAccessInterface, ViewRecipeDataAccessInterface {
    private static final String API = "https://www.themealdb.com/api/json/v1/1/";
    private static final String ID_PREFIX = "meal:";
    private static final int CONNECT_TIMEOUT_SECONDS = 10;
    private static final int CALL_TIMEOUT_SECONDS = 15;
    private static final int HTTP_OK = 200;
    private static final int MAX_INGREDIENTS = 20;
    private final Transport transport;

    /**
     * Creates a DAO using the educational API key and a bounded HTTP timeout.
     */
    public MealDbRecipeDataAccessObject() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .callTimeout(Duration.ofSeconds(CALL_TIMEOUT_SECONDS))
                .build();
        this.transport = uri -> {
            Request request = new Request.Builder().url(uri.toString()).get().build();
            try (Response response = client.newCall(request).execute()) {
                if (response.code() != HTTP_OK) {
                    throw new IOException("Recipe service returned HTTP " + response.code());
                }
                ResponseBody body = response.body();
                if (body == null) {
                    throw new IOException("Recipe service returned an empty response body");
                }
                return body.string();
            }
        };
    }

    /**
     * Creates a DAO with a transport, allowing tests to avoid network access.
     *
     * @param transport the request transport
     * @throws NullPointerException if transport is null
     */
    MealDbRecipeDataAccessObject(Transport transport) {
        this.transport = Objects.requireNonNull(transport);
    }

    @FunctionalInterface
    interface Transport {
        /**
         * Retrieves the response body for a request.
         *
         * @param uri the request URI
         * @return the response body
         * @throws IOException if the request cannot be completed
         */
        String get(URI uri) throws IOException;
    }

    /**
     * Searches TheMealDB for recipes by name. Makes one request.
     *
     * @param keyword non-null recipe name or search text
     * @return one result per matching recipe, or an empty list if none match
     * @throws IOException if the request fails, is interrupted, or the response cannot be converted
     * @throws NullPointerException if keyword is null
     */
    @Override
    public List<RecipeSearchResult> searchByName(String keyword) throws IOException {
        return toResults(getMeals("search.php?s=" + encode(keyword)));
    }

    /**
     * Searches TheMealDB for recipes containing an ingredient. Makes one request;
     * full details are not loaded.
     *
     * @param keyword non-null ingredient name
     * @return one result per matching recipe, or an empty list if none match
     * @throws IOException if the request fails, is interrupted, or the response cannot be converted
     * @throws NullPointerException if keyword is null
     */
    @Override
    public List<RecipeSearchResult> searchByIngredient(String keyword) throws IOException {
        String ingredient = keyword.strip().replaceAll("\\s+", "_");
        return toResults(getMeals("filter.php?i=" + encode(ingredient)));
    }

    /**
     * Loads the full details of a recipe. Makes one request for identifiers
     * issued by this DAO and none for identifiers from other sources.
     *
     * @param recipeId non-null, source-qualified recipe identifier
     * @return the recipe, or an empty optional if TheMealDB has no such recipe
     * @throws IOException if the request fails, is interrupted, or the response cannot be converted
     * @throws NullPointerException if recipeId is null
     */
    @Override
    public Optional<Recipe> findById(String recipeId) throws IOException {
        if (!recipeId.startsWith(ID_PREFIX) || recipeId.length() == ID_PREFIX.length()) {
            return Optional.empty();
        }
        final String mealId = recipeId.substring(ID_PREFIX.length());
        final JSONArray meals = getMeals("lookup.php?i=" + encode(mealId));
        if (meals.isEmpty()) {
            return Optional.empty();
        }
        try {
            final Recipe recipe = toRecipe(meals.getJSONObject(0));
            if (!recipe.getId().equals(recipeId)) {
                throw new IOException("Recipe lookup returned an unexpected ID");
            }
            return Optional.of(recipe);
        }
        catch (JSONException | IllegalArgumentException exception) {
            throw new IOException("Invalid recipe data", exception);
        }
    }

    private JSONArray getMeals(String endpoint) throws IOException {
        String response = transport.get(URI.create(API + endpoint));
        try {
            JSONObject root = new JSONObject(response);
            if (!root.has("meals")) {
                throw new IOException("Recipe response is missing meals");
            }
            return root.isNull("meals") ? new JSONArray() : root.getJSONArray("meals");
        }
        catch (JSONException exception) {
            throw new IOException("Invalid recipe response", exception);
        }
    }

    private static List<RecipeSearchResult> toResults(JSONArray meals) throws IOException {
        List<RecipeSearchResult> results = new ArrayList<>();
        try {
            for (int i = 0; i < meals.length(); i++) {
                JSONObject meal = meals.getJSONObject(i);
                results.add(new RecipeSearchResult(ID_PREFIX + required(meal, "idMeal"),
                        required(meal, "strMeal"), toUri(optional(meal, "strMealThumb"))));
            }
            return results;
        }
        catch (JSONException | IllegalArgumentException exception) {
            throw new IOException("Invalid recipe data", exception);
        }
    }

    private static Recipe toRecipe(JSONObject meal) throws IOException {
        final List<RecipeIngredient> ingredients = new ArrayList<>();
        for (int i = 1; i <= MAX_INGREDIENTS; i++) {
            final String ingredient = optional(meal, "strIngredient" + i);
            if (ingredient != null && !ingredient.isBlank()) {
                final String measure = optional(meal, "strMeasure" + i);
                ingredients.add(new RecipeIngredient(IngredientName.fromRawName(ingredient),
                        measure == null ? "" : measure.strip()));
            }
        }
        return new Recipe(ID_PREFIX + required(meal, "idMeal"), required(meal, "strMeal"),
                optional(meal, "strCategory"), optional(meal, "strArea"),
                optional(meal, "strInstructions"), toUri(optional(meal, "strMealThumb")),
                ingredients);
    }

    private static URI toUri(String text) {
        return text == null || text.isBlank() ? null : URI.create(text);
    }

    private static String required(JSONObject json, String key) throws IOException {
        String value = optional(json, key);
        if (value == null || value.isBlank()) {
            throw new IOException("Recipe response is missing " + key);
        }
        return value;
    }

    private static String optional(JSONObject json, String key) {
        return json.isNull(key) ? null : json.getString(key);
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}

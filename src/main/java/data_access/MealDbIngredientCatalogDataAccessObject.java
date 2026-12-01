package data_access;

import entity.IngredientName;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.add_pantry_item.FridgeIngredientCatalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads the ingredient names from TheMealDB and keeps a local copy for offline use.
 */
public final class MealDbIngredientCatalogDataAccessObject {
    private static final String INGREDIENTS_URL =
            "https://www.themealdb.com/api/json/v1/1/list.php?i=list";
    private static final System.Logger LOGGER =
            System.getLogger(MealDbIngredientCatalogDataAccessObject.class.getName());

    private final Path cacheFile;
    private final IngredientSource source;
    private FridgeIngredientCatalog catalog;

    /**
     * Creates a loader that uses the public TheMealDB ingredient list.
     *
     * @param cacheFile the local copy of the ingredient list
     */
    public MealDbIngredientCatalogDataAccessObject(Path cacheFile) {
        this(cacheFile, new OkHttpClient.Builder().callTimeout(Duration.ofSeconds(15)).build());
    }

    private MealDbIngredientCatalogDataAccessObject(Path cacheFile, OkHttpClient client) {
        this(cacheFile, () -> {
            final Request request = new Request.Builder().url(INGREDIENTS_URL).build();
            try (Response response = client.newCall(request).execute()) {
                final ResponseBody body = response.body();
                if (!response.isSuccessful() || body == null) {
                    throw new IOException("Ingredient list request returned HTTP " + response.code());
                }
                return body.string();
            }
        });
    }

    MealDbIngredientCatalogDataAccessObject(Path cacheFile, IngredientSource source) {
        this.cacheFile = cacheFile.toAbsolutePath();
        this.source = source;
    }

    /**
     * Loads the cached catalog, fetching a fresh copy if the cache is missing or corrupt.
     *
     * @return an immutable catalog for suggestions and membership checks
     * @throws IOException if neither the local copy nor TheMealDB provides a usable list
     */
    public synchronized FridgeIngredientCatalog load() throws IOException {
        if (catalog != null) {
            return catalog;
        }
        try {
            catalog = parse(Files.readString(cacheFile));
        }
        catch (IOException unavailableCache) {
            final String json = source.fetch();
            catalog = parse(json);
            try {
                writeCache(json);
            }
            catch (IOException unavailableDisk) {
                LOGGER.log(System.Logger.Level.WARNING, "Could not cache the ingredient list", unavailableDisk);
            }
        }
        return catalog;
    }

    private void writeCache(String json) throws IOException {
        final Path folder = Files.createDirectories(cacheFile.getParent());
        final Path temporaryFile = Files.createTempFile(folder, "ingredients-", ".tmp");
        try {
            Files.writeString(temporaryFile, json);
            Files.move(temporaryFile, cacheFile, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static FridgeIngredientCatalog parse(String json) throws IOException {
        final Set<String> names = new LinkedHashSet<>();
        try {
            final JSONArray entries = new JSONObject(json).getJSONArray("meals");
            for (int index = 0; index < entries.length(); index++) {
                final JSONObject entry = entries.optJSONObject(index);
                if (entry != null && entry.opt("strIngredient") instanceof String rawName
                        && !rawName.replace('_', ' ').trim().isBlank()) {
                    names.add(rawName.strip());
                }
            }
        }
        catch (JSONException exception) {
            throw new IOException("Invalid ingredient list", exception);
        }
        if (names.isEmpty()) {
            throw new IOException("Ingredient list contains no names");
        }
        final List<IngredientName> ingredients = names.stream()
                .sorted(String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder()))
                .map(IngredientName::fromRawName)
                .toList();
        return new Catalog(ingredients, Set.copyOf(ingredients));
    }

    @FunctionalInterface
    interface IngredientSource {
        String fetch() throws IOException;
    }

    private record Catalog(List<IngredientName> ingredients,
                           Set<IngredientName> knownNames) implements FridgeIngredientCatalog {
        @Override
        public boolean contains(IngredientName name) {
            return knownNames.contains(name);
        }

        @Override
        public List<String> suggest(String query) {
            final String text = query.strip();
            final String prefix = text.replace('_', ' ').replaceAll("\\s+", " ").trim();
            if (prefix.isEmpty()) {
                return List.of();
            }
            final String key = IngredientName.fromRawName(text).getKey();
            return ingredients.stream()
                    .filter(name -> name.getKey().equals(key)
                            || name.getKey().regionMatches(true, 0, prefix, 0, prefix.length())
                            || name.getDisplayName().regionMatches(true, 0, text, 0, text.length()))
                    .map(IngredientName::getDisplayName)
                    .toList();
        }
    }
}

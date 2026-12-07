package entity;

import java.util.Locale;
import java.util.Map;

/**
 * The name of an ingredient. Equality is based on a normalized key so names
 * received from the UI and TheMealDB can be compared consistently.
 *
 * <p>The key is built in two steps: the raw name is lower-cased and its
 * spaces and underscores are collapsed, then known aliases are replaced with
 * one canonical name (for example "Tomatoes" and "Tomato"). Only spellings of
 * the same ingredient are aliases; related ingredients such as "Chopped
 * Tomatoes" and "Tomato" stay different. The display name is never changed.</p>
 */
public final class IngredientName {
    /**
     * Normalized alias to normalized canonical name. A canonical name is never
     * itself an alias, so normalizing a key again gives the same key.
     */
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("buns", "bun"),
            Map.entry("chicken breasts", "chicken breast"),
            Map.entry("eggs", "egg"),
            Map.entry("lemons", "lemon"),
            Map.entry("onions", "onion"),
            Map.entry("tomatoes", "tomato"),
            Map.entry("free-range eggs, beaten", "free-range egg, beaten"),
            Map.entry("chilli powder", "chili powder"),
            Map.entry("tinned tomatos", "canned tomatoes"),
            Map.entry("tinned tomatoes", "canned tomatoes"),
            Map.entry("scallions", "spring onions"),
            Map.entry("courgettes", "zucchini"),
            Map.entry("powdered sugar", "icing sugar"),
            Map.entry("all purpose flour", "plain flour"),
            Map.entry("minced beef", "ground beef"));

    private final String displayName;
    private final String key;

    /**
     * Creates a name from an already trimmed display name and its key.
     * Use {@link #fromRawName(String)} instead.
     *
     * @param displayName the name as shown to the user
     * @param key the normalized key
     */
    private IngredientName(String displayName, String key) {
        this.displayName = displayName;
        this.key = key;
    }

    /**
     * Creates an ingredient name from user- or API-provided text.
     *
     * @param rawName the ingredient name
     * @return the ingredient name with its display name and normalized key
     * @throws IllegalArgumentException if the name is null or blank
     */
    public static IngredientName fromRawName(String rawName) throws IllegalArgumentException {
        if (rawName == null) {
            throw new IllegalArgumentException("ingredient name cannot be null");
        }

        String displayName = rawName.trim();
        String key = normalize(rawName);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("ingredient name cannot be blank");
        }

        return new IngredientName(displayName, key);
    }

    /**
     * Returns the name as the user or the API wrote it, trimmed.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the normalized name used for comparison: lower-cased, with
     * spaces and underscores collapsed and known aliases replaced.
     *
     * @return the normalized key
     */
    public String getKey() {
        return key;
    }

    /**
     * Returns the alias table, for tests.
     *
     * @return the unmodifiable map from alias to canonical name
     */
    static Map<String, String> aliases() {
        return ALIASES;
    }

    private static String normalize(String rawName) {
        final String spelling = rawName
                .replace('_', ' ')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
        return ALIASES.getOrDefault(spelling, spelling);
    }

    /**
     * Compares names by their normalized keys, so different spellings of
     * the same ingredient are equal.
     *
     * @param other the object to compare with
     * @return true if other is an ingredient name with the same key
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof IngredientName)) {
            return false;
        }
        final IngredientName that = (IngredientName) other;
        return key.equals(that.key);
    }

    /**
     * Returns a hash code of the key, consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return key.hashCode();
    }

    /**
     * Returns the display name.
     *
     * @return the name as shown to the user
     */
    @Override
    public String toString() {
        return displayName;
    }
}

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

    /*
    TODO
     */
    private IngredientName(String displayName, String key) {
        this.displayName = displayName;
        this.key = key;
    }

    /**
     * Returns whether text can be used as an ingredient name, so callers can
     * check user input without catching an exception. A name is valid when it
     * is not null and has something other than spaces and underscores.
     * {@link #fromRawName(String)} accepts exactly the valid names.
     *
     * @param rawName the text to check; may be null
     * @return true if {@link #fromRawName(String)} would accept it
     */
    public static boolean isValid(String rawName) {
        return rawName != null && !normalize(rawName).isEmpty();
    }

    /**
     * Creates an ingredient name from user- or API-provided text.
     *
     * @param rawName the ingredient name
     * @throws IllegalArgumentException if the name is null or blank
     * @see #isValid(String)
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

    /*
    TODO
     */
    public String getDisplayName() {
        return displayName;
    }

    /*
    TODO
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

    /*
    TODO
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

    /*
    TODO
     */
    @Override
    public int hashCode() {
        return key.hashCode();
    }

    /*
    TODO
     */
    @Override
    public String toString() {
        return displayName;
    }
}

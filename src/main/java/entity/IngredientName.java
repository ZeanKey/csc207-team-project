package entity;

import java.util.HashMap;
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
 *
 * <p>The aliases are data, so this class does not load them: the app reads
 * them at startup and passes them in once with
 * {@link #installAliases(Map)}, before any name is created. Until then no
 * aliases are used.</p>
 */
public final class IngredientName {
    /**
     * Normalized alias to normalized canonical name. A canonical name is never
     * itself an alias, so normalizing a key again gives the same key.
     */
    private static volatile Map<String, String> aliases = Map.of();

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
     * Creates an ingredient name from user- or API-provided text.
     *
     * @param rawName the ingredient name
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
     * Builds an alias table from raw names, normalizing both sides the same
     * way as ingredient names, and checks that it is usable.
     *
     * @param rawAliases each alias mapped to its canonical name, as written
     * @return the unmodifiable map from normalized alias to normalized canonical name
     * @throws IllegalArgumentException if a name is blank, an alias maps to itself,
     *     two aliases mean the same name but map to different names, or a
     *     canonical name is also an alias
     */
    public static Map<String, String> toAliasTable(Map<String, String> rawAliases) {
        final Map<String, String> table = new HashMap<>();
        for (Map.Entry<String, String> entry : rawAliases.entrySet()) {
            final String alias = spelling(entry.getKey());
            final String canonical = spelling(entry.getValue());
            if (alias.isEmpty() || canonical.isEmpty()) {
                throw new IllegalArgumentException("Ingredient alias names cannot be blank");
            }
            if (alias.equals(canonical)) {
                throw new IllegalArgumentException("\"" + alias + "\" is an alias of itself");
            }
            final String previous = table.putIfAbsent(alias, canonical);
            if (previous != null && !previous.equals(canonical)) {
                throw new IllegalArgumentException("\"" + alias + "\" is an alias of two names");
            }
        }
        for (String canonical : table.values()) {
            if (table.containsKey(canonical)) {
                throw new IllegalArgumentException("\"" + canonical
                        + "\" is used as a canonical name and as an alias");
            }
        }
        return Map.copyOf(table);
    }

    /**
     * Sets the aliases used by every ingredient name. Call this once at
     * startup, before any name is created. Installing the same table again
     * does nothing, so building the app twice (as tests do) is safe.
     *
     * @param rawAliases each alias mapped to its canonical name, as written
     * @throws IllegalArgumentException if the table is not usable, see {@link #toAliasTable(Map)}
     * @throws IllegalStateException if a different table is already installed
     */
    public static synchronized void installAliases(Map<String, String> rawAliases) {
        final Map<String, String> table = toAliasTable(rawAliases);
        if (aliases.isEmpty()) {
            aliases = table;
        }
        else if (!aliases.equals(table)) {
            throw new IllegalStateException("Different ingredient aliases are already installed");
        }
    }

    /**
     * Returns the installed alias table, for tests.
     *
     * @return the unmodifiable map from normalized alias to normalized canonical name
     */
    static Map<String, String> aliases() {
        return aliases;
    }

    /**
     * Removes the installed aliases, so tests can install their own.
     */
    static synchronized void resetAliases() {
        aliases = Map.of();
    }

    private static String normalize(String rawName) {
        final String spelling = spelling(rawName);
        return aliases.getOrDefault(spelling, spelling);
    }

    private static String spelling(String rawName) {
        return rawName
                .replace('_', ' ')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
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

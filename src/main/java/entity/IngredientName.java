package entity;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The name of an ingredient. Equality is based on a normalized key so names
 * received from the UI and TheMealDB can be compared consistently.
 *
 * <p>The key is built in two steps: the raw name is lower-cased and its
 * spaces and underscores are collapsed, then known aliases are replaced with
 * one canonical name (for example "Tomatoes" and "Tomato"). The aliases are
 * part of what a name means, so they are read once from a data file bundled
 * with the app ({@value #ALIAS_FILE}), the first time a name is created. Only spellings of
 * the same ingredient are aliases; related ingredients such as "Chopped
 * Tomatoes" and "Tomato" stay different. The display name is never changed.</p>
 */
public final class IngredientName {
    static final String ALIAS_FILE = "/ingredient_aliases.txt";
    private static final String COMMENT = "#";
    private static final String SEPARATOR = "=";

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
     * Returns the alias table, for tests.
     *
     * @return the unmodifiable map from normalized alias to normalized canonical name
     */
    static Map<String, String> aliases() {
        return Aliases.TABLE;
    }

    /**
     * Reads an alias file from the class path.
     *
     * @param resource the absolute resource name
     * @return the unmodifiable map from normalized alias to normalized canonical name
     * @throws IllegalStateException if the file is missing or invalid
     */
    static Map<String, String> loadAliases(String resource) {
        final InputStream stream = IngredientName.class.getResourceAsStream(resource);
        if (stream == null) {
            throw new IllegalStateException("Ingredient alias file " + resource + " is missing");
        }
        return readAliases(stream, resource);
    }

    /**
     * Reads and closes an alias file.
     *
     * @param stream the file's contents, in UTF-8
     * @param name the file name used in error messages
     * @return the unmodifiable map from normalized alias to normalized canonical name
     * @throws UncheckedIOException if the stream cannot be read
     * @throws IllegalStateException if the file is invalid
     */
    static Map<String, String> readAliases(InputStream stream, String name) {
        try (stream) {
            return parseAliases(new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                    .lines().toList());
        }
        catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + name, exception);
        }
    }

    /**
     * Parses alias lines of the form "alias = canonical name". Blank lines and
     * lines starting with "#" are ignored.
     *
     * @param lines the lines of an alias file
     * @return the unmodifiable map from normalized alias to normalized canonical name
     * @throws IllegalStateException if a line is malformed, an alias is listed
     *     twice, or a canonical name is also an alias
     */
    static Map<String, String> parseAliases(List<String> lines) {
        final Map<String, String> table = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith(COMMENT)) {
                continue;
            }
            final int separator = line.indexOf(SEPARATOR);
            final String alias = separator < 0 ? "" : spelling(line.substring(0, separator));
            final String canonical = separator < 0 ? "" : spelling(line.substring(separator + 1));
            if (alias.isEmpty() || canonical.isEmpty() || alias.equals(canonical)) {
                throw invalid(i, "expected \"alias = canonical name\"");
            }
            if (table.containsKey(alias)) {
                throw invalid(i, "\"" + alias + "\" is listed twice");
            }
            table.put(alias, canonical);
        }
        for (String canonical : table.values()) {
            if (table.containsKey(canonical)) {
                throw new IllegalStateException("Ingredient alias \"" + canonical
                        + "\" is used as a canonical name and as an alias");
            }
        }
        return Map.copyOf(table);
    }

    private static IllegalStateException invalid(int index, String reason) {
        return new IllegalStateException("Ingredient alias line " + (index + 1) + ": " + reason);
    }

    private static String normalize(String rawName) {
        final String spelling = spelling(rawName);
        return Aliases.TABLE.getOrDefault(spelling, spelling);
    }

    private static String spelling(String rawName) {
        return rawName
                .replace('_', ' ')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Holds the alias table, which the JVM loads once and thread-safely the
     * first time a name is normalized (lazy holder idiom).
     */
    private static final class Aliases {
        private static final Map<String, String> TABLE = loadAliases(ALIAS_FILE);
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

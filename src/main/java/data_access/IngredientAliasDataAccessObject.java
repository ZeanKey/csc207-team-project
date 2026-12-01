package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Reads the ingredient alias file bundled with the app. Each line is
 * {@code alias = canonical name}; blank lines and lines starting with "#" are
 * ignored. The names are returned as written: {@code IngredientName}
 * normalizes them and checks the table when it is installed.
 */
public final class IngredientAliasDataAccessObject {
    /**
     * The class path location of the bundled alias file.
     */
    public static final String BUNDLED_FILE = "/ingredient_aliases.txt";
    private static final String COMMENT = "#";
    private static final String SEPARATOR = "=";

    private final String resource;

    /**
     * Creates a DAO for the bundled alias file.
     */
    public IngredientAliasDataAccessObject() {
        this(BUNDLED_FILE);
    }

    /**
     * Creates a DAO for another alias file on the class path, for tests.
     *
     * @param resource the absolute class path location
     * @throws NullPointerException if resource is null
     */
    IngredientAliasDataAccessObject(String resource) {
        this.resource = Objects.requireNonNull(resource);
    }

    /**
     * Reads every alias in the file.
     *
     * @return each alias mapped to its canonical name, as written, in file order
     * @throws IOException if the file is missing, cannot be read, or has a malformed line
     */
    public Map<String, String> loadAliases() throws IOException {
        final InputStream stream = IngredientAliasDataAccessObject.class.getResourceAsStream(resource);
        if (stream == null) {
            throw new IOException("Ingredient alias file " + resource + " is missing");
        }
        try (stream) {
            return parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
        }
    }

    /**
     * Parses the lines of an alias file.
     *
     * @param lines the lines of the file
     * @return each alias mapped to its canonical name, as written, in file order
     * @throws IOException if a line is not "alias = canonical name" or an alias is listed twice
     */
    static Map<String, String> parse(List<String> lines) throws IOException {
        final Map<String, String> aliases = new LinkedHashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith(COMMENT)) {
                continue;
            }
            final int separator = line.indexOf(SEPARATOR);
            final String alias = separator < 0 ? "" : line.substring(0, separator).trim();
            final String canonical = separator < 0 ? "" : line.substring(separator + 1).trim();
            if (alias.isEmpty() || canonical.isEmpty()) {
                throw new IOException("Ingredient alias line " + (i + 1)
                        + ": expected \"alias = canonical name\"");
            }
            if (aliases.putIfAbsent(alias, canonical) != null) {
                throw new IOException("Ingredient alias line " + (i + 1)
                        + ": \"" + alias + "\" is listed twice");
            }
        }
        return aliases;
    }
}

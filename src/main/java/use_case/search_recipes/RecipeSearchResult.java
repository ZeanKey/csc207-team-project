package use_case.search_recipes;

import java.net.URI;
import java.util.Objects;

/**
 * One recipe found by a search, as returned by the data source.
 *
 * <p>Only holds what a result list needs. The full recipe is loaded by its
 * identifier when the user opens it.</p>
 */
public final class RecipeSearchResult {
    private final String id;
    private final String name;
    private final URI thumbnail;

    /**
     * Creates a search result.
     *
     * @param id the source-qualified recipe identifier
     * @param name the recipe name
     * @param thumbnail the picture location, or null if there is none
     * @throws NullPointerException if id or name is null
     */
    public RecipeSearchResult(String id, String name, URI thumbnail) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.thumbnail = thumbnail;
    }

    /**
     * Returns the source-qualified recipe identifier.
     *
     * @return the identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the recipe name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the picture location.
     *
     * @return the location, or null if there is none
     */
    public URI getThumbnail() {
        return thumbnail;
    }
}

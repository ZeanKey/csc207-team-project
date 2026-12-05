package use_case.view_recipe;

import java.net.URI;
import java.util.List;

/**
 * The details of an opened recipe and the handle of its snapshot.
 */
public final class ViewRecipeOutputData {
    private final String snapshotHandle;
    private final String name;
    private final String category;
    private final String area;
    private final String instructions;
    private final URI thumbnail;
    private final List<RecipeIngredientOutputData> ingredients;

    /**
     * Creates the details of an opened recipe.
     *
     * @param snapshotHandle the opaque handle of the stored snapshot
     * @param name the recipe name
     * @param category the category, or null if unavailable
     * @param area the area, or null if unavailable
     * @param instructions the preparation instructions, or null if unavailable
     * @param thumbnail the picture location, or null if there is none
     * @param ingredients the ingredient lines, in recipe order
     * @throws NullPointerException if ingredients is null
     */
    public ViewRecipeOutputData(String snapshotHandle, String name, String category, String area,
                                String instructions, URI thumbnail,
                                List<RecipeIngredientOutputData> ingredients) {
        this.snapshotHandle = snapshotHandle;
        this.name = name;
        this.category = category;
        this.area = area;
        this.instructions = instructions;
        this.thumbnail = thumbnail;
        this.ingredients = List.copyOf(ingredients);
    }

    /**
     * Returns the opaque handle of the stored snapshot.
     *
     * @return the handle
     */
    public String getSnapshotHandle() {
        return snapshotHandle;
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
     * Returns the category.
     *
     * @return the category, or null if unavailable
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the area.
     *
     * @return the area, or null if unavailable
     */
    public String getArea() {
        return area;
    }

    /**
     * Returns the preparation instructions.
     *
     * @return the instructions, or null if unavailable
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Returns the picture location.
     *
     * @return the location, or null if there is none
     */
    public URI getThumbnail() {
        return thumbnail;
    }

    /**
     * Returns the ingredient lines.
     *
     * @return an unmodifiable list of ingredient lines, in recipe order
     */
    public List<RecipeIngredientOutputData> getIngredients() {
        return ingredients;
    }
}

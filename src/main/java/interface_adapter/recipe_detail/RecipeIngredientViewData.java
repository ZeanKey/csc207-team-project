package interface_adapter.recipe_detail;

/**
 * What the details page shows for one ingredient line.
 */
public final class RecipeIngredientViewData {
    private final String name;
    private final String measure;

    /**
     * Creates the view data for one ingredient line.
     *
     * @param name the ingredient name
     * @param measure the amount, or null or empty if none is given
     */
    public RecipeIngredientViewData(String name, String measure) {
        this.name = name == null ? "" : name;
        this.measure = measure == null ? "" : measure;
    }

    /**
     * Returns the ingredient name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the amount.
     *
     * @return the amount, or an empty string if none is given
     */
    public String getMeasure() {
        return measure;
    }
}

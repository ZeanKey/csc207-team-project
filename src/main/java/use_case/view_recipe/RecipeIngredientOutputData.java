package use_case.view_recipe;

/**
 * One ingredient line of an opened recipe.
 */
public final class RecipeIngredientOutputData {
    private final String name;
    private final String measure;

    /**
     * Creates an ingredient line.
     *
     * @param name the ingredient name to show
     * @param measure the amount, or an empty string if none is given
     */
    public RecipeIngredientOutputData(String name, String measure) {
        this.name = name;
        this.measure = measure;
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

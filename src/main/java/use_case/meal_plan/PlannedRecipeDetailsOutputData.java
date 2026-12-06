package use_case.meal_plan;

/**
 * The extra details a planned meal keeps about its recipe, as plain data:
 * category, area, instructions and the picture address. Each one is an empty
 * string when it is unknown, for example for meals planned before these
 * details were saved.
 */
public class PlannedRecipeDetailsOutputData {

    /** No details, used for empty cells. */
    public static final PlannedRecipeDetailsOutputData NONE =
            new PlannedRecipeDetailsOutputData(null, null, null, null);

    private final String category;
    private final String area;
    private final String instructions;
    private final String thumbnailUrl;

    /**
     * Creates the details. A null value is stored as an empty string.
     *
     * @param category the recipe category, e.g. "Vegetarian", or null
     * @param area the cuisine the recipe comes from, e.g. "Italian", or null
     * @param instructions the preparation instructions, or null
     * @param thumbnailUrl the address of the recipe picture, or null
     */
    public PlannedRecipeDetailsOutputData(String category, String area, String instructions,
                                          String thumbnailUrl) {
        this.category = orEmpty(category);
        this.area = orEmpty(area);
        this.instructions = orEmpty(instructions);
        this.thumbnailUrl = orEmpty(thumbnailUrl);
    }

    private static String orEmpty(String text) {
        if (text == null) {
            return "";
        }
        return text;
    }

    /**
     * Returns the recipe category, or an empty string if unknown.
     *
     * @return the category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the cuisine the recipe comes from, or an empty string if unknown.
     *
     * @return the area
     */
    public String getArea() {
        return area;
    }

    /**
     * Returns the preparation instructions, or an empty string if unknown.
     *
     * @return the instructions
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Returns the address of the recipe picture, or an empty string if there is none.
     *
     * @return the picture address
     */
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
}

package interface_adapter.recipe_detail;

import java.util.ArrayList;
import java.util.List;

/**
 * State of the recipe details display. It is shared by every use case that
 * shows a recipe, so each one fills it with its own presenter. Text fields are
 * empty strings when the information is unavailable.
 */
public class RecipeDetailState {
    private String snapshotHandle = "";
    private String name = "";
    private String category = "";
    private String area = "";
    private String instructions = "";
    private String thumbnailUrl = "";
    private List<RecipeIngredientViewData> ingredients = new ArrayList<>();
    private String message = "";
    private String returnViewName = "";

    /**
     * Returns the handle of the recipe snapshot being shown.
     *
     * @return the handle, or an empty string if no snapshot is shown
     */
    public String getSnapshotHandle() {
        return snapshotHandle;
    }

    /**
     * Sets the handle of the recipe snapshot being shown.
     *
     * @param snapshotHandle the handle, or null for none
     */
    public void setSnapshotHandle(String snapshotHandle) {
        this.snapshotHandle = orEmpty(snapshotHandle);
    }

    /**
     * Returns the recipe name.
     *
     * @return the name, or an empty string if no recipe is shown
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the recipe name.
     *
     * @param name the name, or null for none
     */
    public void setName(String name) {
        this.name = orEmpty(name);
    }

    /**
     * Returns the recipe category.
     *
     * @return the category, or an empty string if unavailable
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the recipe category.
     *
     * @param category the category, or null if unavailable
     */
    public void setCategory(String category) {
        this.category = orEmpty(category);
    }

    /**
     * Returns the recipe area.
     *
     * @return the area, or an empty string if unavailable
     */
    public String getArea() {
        return area;
    }

    /**
     * Sets the recipe area.
     *
     * @param area the area, or null if unavailable
     */
    public void setArea(String area) {
        this.area = orEmpty(area);
    }

    /**
     * Returns the preparation instructions.
     *
     * @return the instructions, or an empty string if unavailable
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Sets the preparation instructions.
     *
     * @param instructions the instructions, or null if unavailable
     */
    public void setInstructions(String instructions) {
        this.instructions = orEmpty(instructions);
    }

    /**
     * Returns the picture address.
     *
     * @return the address, or an empty string if there is no picture
     */
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /**
     * Sets the picture address.
     *
     * @param thumbnailUrl the address, or null if there is no picture
     */
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = orEmpty(thumbnailUrl);
    }

    /**
     * Returns the ingredient lines, in recipe order.
     *
     * @return the ingredient lines
     */
    public List<RecipeIngredientViewData> getIngredients() {
        return ingredients;
    }

    /**
     * Replaces the ingredient lines.
     *
     * @param ingredients the ingredient lines, in recipe order
     */
    public void setIngredients(List<RecipeIngredientViewData> ingredients) {
        this.ingredients = new ArrayList<>(ingredients);
    }

    /**
     * Returns the info or error message to show, or an empty string.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the info or error message.
     *
     * @param message the message, or null for none
     */
    public void setMessage(String message) {
        this.message = orEmpty(message);
    }

    /**
     * Returns the name of the page "Back" returns to.
     *
     * @return the view name, or an empty string if there is nowhere to return to
     */
    public String getReturnViewName() {
        return returnViewName;
    }

    /**
     * Sets the name of the page "Back" returns to. The presenter that opens
     * the details sets it to the page the recipe was opened from.
     *
     * @param returnViewName the view name, or null for none
     */
    public void setReturnViewName(String returnViewName) {
        this.returnViewName = orEmpty(returnViewName);
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text;
    }
}

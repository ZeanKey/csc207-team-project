package entity;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A recipe assigned to a meal slot: a self-contained snapshot of the recipe
 * taken when the meal was planned, plus a cooked flag.
 *
 * <p>After planning, nothing reads the recipe again for this meal: the recipe
 * id is kept only as a reference, and the snapshot is never synced with any
 * recipe source. Category, area, instructions and thumbnail may be
 * {@code null} when unavailable, including for meals saved before these
 * fields existed.</p>
 */
public class PlannedMeal {

    private final String recipeId;
    private final String recipeName;
    private final String category;
    private final String area;
    private final String instructions;
    private final URI thumbnail;
    private final List<RecipeIngredient> ingredients;
    private boolean cooked;

    /**
     * Creates a planned meal that has not been cooked yet, without the
     * optional details.
     *
     * @param recipeId the recipe id
     * @param recipeName the recipe name
     * @param ingredients a copy of the recipe ingredients
     * @throws IllegalArgumentException if any argument is null
     */
    public PlannedMeal(String recipeId, String recipeName, List<RecipeIngredient> ingredients) {
        this(recipeId, recipeName, null, null, null, null, ingredients);
    }

    /**
     * Creates a planned meal that has not been cooked yet. Use
     * {@link #fromRecipe(Recipe)} to plan a recipe and
     * {@link #restore(String, String, String, String, String, URI, List, boolean)}
     * to rebuild a saved one.
     *
     * @param recipeId the recipe id
     * @param recipeName the recipe name
     * @param category the recipe category, or null if unavailable
     * @param area the recipe area, or null if unavailable
     * @param instructions the preparation instructions, or null if unavailable
     * @param thumbnail the picture location, or null if unavailable
     * @param ingredients a copy of the recipe ingredients
     * @throws IllegalArgumentException if recipeId, recipeName or ingredients is null
     */
    public PlannedMeal(String recipeId, String recipeName, String category, String area,
                       String instructions, URI thumbnail, List<RecipeIngredient> ingredients) {
        if (recipeId == null || recipeName == null) {
            throw new IllegalArgumentException("Recipe id and name cannot be null");
        }
        if (ingredients == null) {
            throw new IllegalArgumentException("Ingredients cannot be null");
        }
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.category = category;
        this.area = area;
        this.instructions = instructions;
        this.thumbnail = thumbnail;
        this.ingredients = new ArrayList<>(ingredients);
        this.cooked = false;
    }

    /**
     * Creates an uncooked planned meal holding a snapshot of a recipe
     * (static factory method).
     *
     * @param recipe the recipe being planned
     * @return a new planned meal with every detail of the recipe
     * @throws IllegalArgumentException if recipe is null
     */
    public static PlannedMeal fromRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe cannot be null");
        }
        return new PlannedMeal(recipe.getId(), recipe.getName(), recipe.getCategory(),
                recipe.getArea(), recipe.getInstruction(), recipe.getThumbnail(),
                recipe.getIngredients());
    }

    /**
     * Rebuilds a planned meal exactly as it was saved, including whether it
     * has been cooked (static factory method). Data access objects use this
     * when loading meal plans, so they never need to call
     * {@link #markCooked()} themselves.
     *
     * @param recipeId the recipe id
     * @param recipeName the recipe name
     * @param category the recipe category, or null if unavailable
     * @param area the recipe area, or null if unavailable
     * @param instructions the preparation instructions, or null if unavailable
     * @param thumbnail the picture location, or null if unavailable
     * @param ingredients the saved ingredients
     * @param cooked whether the meal had been cooked
     * @return the restored meal
     * @throws IllegalArgumentException if recipeId, recipeName or ingredients is null
     */
    public static PlannedMeal restore(String recipeId, String recipeName, String category,
                                      String area, String instructions, URI thumbnail,
                                      List<RecipeIngredient> ingredients, boolean cooked) {
        final PlannedMeal meal = new PlannedMeal(recipeId, recipeName, category, area,
                instructions, thumbnail, ingredients);
        meal.cooked = cooked;
        return meal;
    }

    /**
     * Returns an independent copy of this meal with every field, including
     * the cooked flag (Prototype). Callers never need to rebuild a planned
     * meal from its getters, so a new field cannot be lost in a copy.
     *
     * @return a copy equal to this meal
     */
    public PlannedMeal copy() {
        return restore(recipeId, recipeName, category, area, instructions, thumbnail,
                ingredients, cooked);
    }

    /**
     * Returns the recipe id.
     *
     * @return the recipe id
     */
    public String getRecipeId() {
        return recipeId;
    }

    /**
     * Returns the recipe name.
     *
     * @return the recipe name
     */
    public String getRecipeName() {
        return recipeName;
    }

    /**
     * Returns the recipe category.
     *
     * @return the category, or null if unavailable
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the recipe area.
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
     * @return the location, or null if unavailable
     */
    public URI getThumbnail() {
        return thumbnail;
    }

    /**
     * Returns an unmodifiable view of the ingredients.
     *
     * @return the ingredients
     */
    public List<RecipeIngredient> getIngredients() {
        return Collections.unmodifiableList(ingredients);
    }

    /**
     * Returns whether this meal has already been cooked.
     *
     * @return true if cooked
     */
    public boolean isCooked() {
        return cooked;
    }

    /**
     * Marks this meal as cooked. Fails if it is already cooked.
     */
    public void markCooked() {
        if (cooked) {
            throw new IllegalStateException("Meal is already cooked");
        }
        cooked = true;
    }

    /**
     * Compares every field, including the cooked flag. Planned meals are
     * mutable, so they must not be used as set elements or map keys.
     *
     * @param other the object to compare with
     * @return true if other is a planned meal with the same content
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PlannedMeal)) {
            return false;
        }
        final PlannedMeal that = (PlannedMeal) other;
        return cooked == that.cooked
                && recipeId.equals(that.recipeId)
                && recipeName.equals(that.recipeName)
                && Objects.equals(category, that.category)
                && Objects.equals(area, that.area)
                && Objects.equals(instructions, that.instructions)
                && Objects.equals(thumbnail, that.thumbnail)
                && ingredients.equals(that.ingredients);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(recipeId, recipeName, category, area, instructions, thumbnail,
                ingredients, cooked);
    }
}

package entity;

import java.util.Objects;

public class RecipeIngredient {
    private final IngredientName name;
    private final String measure;

    /**
     * Creates one ingredient line of a recipe.
     *
     * @param name the ingredient name
     * @param measure how much of the ingredient the recipe uses, for example "1 cup"
     */
    public RecipeIngredient(IngredientName name, String measure) {
        this.name = name;
        this.measure = measure;
    }

    /**
     * Returns how much of the ingredient the recipe uses.
     *
     * @return the measure, for example "1 cup"
     */
    public String getMeasureDescription() {
        return this.measure;
    }

    /**
     * Returns the ingredient name as it should be shown to the user.
     *
     * @return the display name of the ingredient
     */
    public String getDisplayName() {
        return this.name.getDisplayName();
    }

    /**
     * Returns the ingredient name as a value object, so ingredients can be
     * compared with IngredientName.equals instead of raw strings.
     *
     * @return the ingredient name
     */
    public IngredientName getName() {
        return this.name;
    }

    /**
     * Compares the ingredient name and the measure.
     *
     * @param other the object to compare with
     * @return true if other is an ingredient with the same name and measure
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RecipeIngredient)) {
            return false;
        }
        final RecipeIngredient that = (RecipeIngredient) other;
        return Objects.equals(name, that.name) && Objects.equals(measure, that.measure);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, measure);
    }
}

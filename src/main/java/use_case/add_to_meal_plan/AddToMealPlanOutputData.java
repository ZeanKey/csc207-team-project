package use_case.add_to_meal_plan;

import java.time.DayOfWeek;

/**
 * The recipe that was added and the slot it was added to.
 */
public final class AddToMealPlanOutputData {
    private final String recipeName;
    private final DayOfWeek day;
    private final String mealType;

    /**
     * Creates the result of adding a recipe.
     *
     * @param recipeName the name of the added recipe
     * @param day the day it was added to
     * @param mealType the meal it was added to, e.g. "DINNER"
     */
    public AddToMealPlanOutputData(String recipeName, DayOfWeek day, String mealType) {
        this.recipeName = recipeName;
        this.day = day;
        this.mealType = mealType;
    }

    /**
     * Returns the name of the added recipe.
     *
     * @return the recipe name
     */
    public String getRecipeName() {
        return recipeName;
    }

    /**
     * Returns the day the recipe was added to.
     *
     * @return the day
     */
    public DayOfWeek getDay() {
        return day;
    }

    /**
     * Returns the meal the recipe was added to.
     *
     * @return the meal type name, e.g. "DINNER"
     */
    public String getMealType() {
        return mealType;
    }
}

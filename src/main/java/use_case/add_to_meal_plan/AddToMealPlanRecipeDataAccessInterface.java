package use_case.add_to_meal_plan;

import entity.Recipe;

import java.util.Optional;

/**
 * Gives back the exact recipe the user opened, by the handle of its snapshot,
 * so the meal is planned from what the user saw rather than a fresh lookup.
 */
public interface AddToMealPlanRecipeDataAccessInterface {
    /**
     * Returns the recipe stored under a snapshot handle.
     *
     * @param snapshotHandle the handle returned when the recipe was opened
     * @return the recipe, or an empty optional if the handle is unknown
     * @throws NullPointerException if snapshotHandle is null
     */
    Optional<Recipe> findSnapshot(String snapshotHandle);
}

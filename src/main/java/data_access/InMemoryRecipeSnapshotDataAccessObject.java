package data_access;

import entity.Recipe;
import use_case.add_to_meal_plan.AddToMealPlanRecipeDataAccessInterface;
import use_case.view_recipe.RecipeSnapshotDataAccessInterface;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the recipes opened during this session in memory. Snapshots are lost
 * when the application closes. One instance should be shared by every use case
 * that works with the recipe a user is looking at.
 */
public final class InMemoryRecipeSnapshotDataAccessObject
        implements RecipeSnapshotDataAccessInterface, AddToMealPlanRecipeDataAccessInterface {
    private final Map<String, Recipe> snapshots = new ConcurrentHashMap<>();

    /**
     * Stores a recipe under a new random handle.
     *
     * @param recipe the recipe to keep
     * @return the new handle
     * @throws NullPointerException if recipe is null
     */
    @Override
    public String save(Recipe recipe) {
        Objects.requireNonNull(recipe);
        final String handle = UUID.randomUUID().toString();
        snapshots.put(handle, recipe);
        return handle;
    }

    /**
     * Returns the recipe stored under a handle.
     *
     * @param handle the handle returned by {@link #save(Recipe)}
     * @return the stored recipe, or an empty optional if the handle is unknown
     * @throws NullPointerException if handle is null
     */
    @Override
    public Optional<Recipe> findSnapshot(String handle) {
        return Optional.ofNullable(snapshots.get(Objects.requireNonNull(handle)));
    }
}

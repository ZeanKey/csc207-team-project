package use_case.add_pantry_item;

import entity.IngredientName;

/**
 * Checks which ingredients can be added to the pantry.
 */
@FunctionalInterface
public interface AddPantryItemIngredientCatalog {
    /**
     * Looks up an ingredient using its normalized identity.
     *
     * @param name the ingredient to check
     * @return whether the catalog contains the name or an equivalent alias
     */
    boolean contains(IngredientName name);
}

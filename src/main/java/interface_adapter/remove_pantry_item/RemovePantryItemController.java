package interface_adapter.remove_pantry_item;

import java.util.Objects;

import use_case.remove_pantry_item.RemovePantryItemInputBoundary;
import use_case.remove_pantry_item.RemovePantryItemInputData;

/**
 * Submits the selected fridge item to the remove use case.
 */
public final class RemovePantryItemController {
    private final RemovePantryItemInputBoundary interactor;

    /**
     * Creates the controller for removing pantry items.
     *
     * @param interactor the remove use case input boundary
     */
    public RemovePantryItemController(RemovePantryItemInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    /**
     * Removes the selected ingredient.
     *
     * @param ingredientName the name or key of the selected ingredient
     */
    public void execute(String ingredientName) {
        interactor.execute(new RemovePantryItemInputData(ingredientName));
    }
}

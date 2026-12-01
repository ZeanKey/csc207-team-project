package interface_adapter.remove_pantry_item;

import java.util.List;

import entity.IngredientName;
import interface_adapter.pantry.PantryItemViewData;
import interface_adapter.pantry.PantryViewModel;
import use_case.remove_pantry_item.RemovePantryItemOutputBoundary;
import use_case.remove_pantry_item.RemovePantryItemOutputData;

/**
 * Publishes removal results to the fridge view model.
 */
public final class RemovePantryItemPresenter implements RemovePantryItemOutputBoundary {
    private final PantryViewModel viewModel;

    /**
     * Creates the presenter for the fridge page.
     *
     * @param viewModel the fridge view model to update
     */
    public RemovePantryItemPresenter(PantryViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(RemovePantryItemOutputData outputData) {
        final String key = IngredientName.fromRawName(outputData.getIngredientName()).getKey();
        final List<PantryItemViewData> remaining = viewModel.getItems().stream()
                .filter(item -> !item.ingredientKey().equals(key))
                .toList();
        viewModel.updateItems(remaining);
    }

    @Override
    public void prepareFailView(RemovePantryItemOutputData outputData) {
        viewModel.showError(outputData.getMessage());
    }
}

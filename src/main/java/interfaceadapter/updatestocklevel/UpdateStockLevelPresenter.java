package interfaceadapter.updatestocklevel;

import entity.IngredientName;
import entity.StockLevel;
import interfaceadapter.pantry.PantryItemViewData;
import interfaceadapter.pantry.PantryViewModel;
import java.util.List;
import usecase.updatestocklevel.UpdateStockLevelOutputBoundary;
import usecase.updatestocklevel.UpdateStockLevelOutputData;

/** Publishes stock update results to the fridge view model. */
public final class UpdateStockLevelPresenter implements UpdateStockLevelOutputBoundary {
  private final PantryViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the fridge view model to update
   */
  public UpdateStockLevelPresenter(PantryViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(UpdateStockLevelOutputData outputData) {
    final String key = IngredientName.fromRawName(outputData.getIngredientName()).getKey();
    final StockLevel stockLevel = outputData.getStockLevel();
    final List<PantryItemViewData> items =
        viewModel.getItems().stream()
            .map(
                item ->
                    item.ingredientKey().equals(key)
                        ? new PantryItemViewData(
                            item.displayName(),
                            item.ingredientKey(),
                            item.expiryDate(),
                            stockLevel,
                            item.expired(),
                            item.expiringSoon())
                        : item)
            .toList();
    viewModel.updateItems(items);
  }

  @Override
  public void prepareFailView(UpdateStockLevelOutputData outputData) {
    viewModel.showError(outputData.getMessage());
  }
}

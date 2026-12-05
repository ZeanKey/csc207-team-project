package interfaceadapter.loadpantry;

import interfaceadapter.pantry.PantryItemViewData;
import interfaceadapter.pantry.PantryViewModel;
import java.util.List;
import usecase.loadpantry.LoadPantryItemOutputData;
import usecase.loadpantry.LoadPantryOutputBoundary;
import usecase.loadpantry.LoadPantryOutputData;

/** Publishes the loaded inventory to the fridge view model. */
public final class LoadPantryPresenter implements LoadPantryOutputBoundary {
  private final PantryViewModel viewModel;

  /** Creates a presenter that publishes the loaded inventory to the given view model. */
  public LoadPantryPresenter(PantryViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(LoadPantryOutputData outputData) {
    final List<PantryItemViewData> items =
        outputData.getItems().stream().map(LoadPantryPresenter::toViewData).toList();
    viewModel.updateItems(items);
  }

  private static PantryItemViewData toViewData(LoadPantryItemOutputData item) {
    return new PantryItemViewData(
        item.getDisplayName(),
        item.getIngredientKey(),
        item.getExpiryDate(),
        item.getStockLevel(),
        item.isExpired(),
        item.isExpiringSoon());
  }
}

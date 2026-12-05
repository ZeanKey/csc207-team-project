package interfaceadapter.addpantryitem;

import usecase.addpantryitem.AddPantryItemOutputBoundary;
import usecase.addpantryitem.AddPantryItemOutputData;

/** Publishes the outcome of saving an ingredient. */
public final class AddPantryItemPresenter implements AddPantryItemOutputBoundary {
  private final AddPantryItemViewModel viewModel;

  /**
   * Creates the presenter for the add dialog.
   *
   * @param viewModel the dialog model to update
   */
  public AddPantryItemPresenter(AddPantryItemViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(AddPantryItemOutputData outputData) {
    viewModel.publish(new AddPantryItemViewModel.State(true, ""));
  }

  @Override
  public void prepareFailView(AddPantryItemOutputData outputData) {
    viewModel.publish(new AddPantryItemViewModel.State(false, outputData.getMessage()));
  }
}

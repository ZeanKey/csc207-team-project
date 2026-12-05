package interfaceadapter.loadshoppinglist;

import interfaceadapter.shoppinglist.ShoppingListPresenterHelper;
import interfaceadapter.shoppinglist.ShoppingListState;
import interfaceadapter.shoppinglist.ShoppingListViewModel;
import usecase.loadshoppinglist.LoadShoppingListOutputBoundary;
import usecase.loadshoppinglist.LoadShoppingListOutputData;

/** Presents loaded shopping-list data into the shopping list ViewModel. */
public class LoadShoppingListPresenter implements LoadShoppingListOutputBoundary {

  private final ShoppingListViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the shopping list view model
   */
  public LoadShoppingListPresenter(ShoppingListViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(LoadShoppingListOutputData outputData) {
    ShoppingListState state = viewModel.getState();
    ShoppingListPresenterHelper.applyList(state, outputData.getShoppingList());
    state.setError("");
    state.setMessage("");
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(LoadShoppingListOutputData outputData) {
    ShoppingListState state = viewModel.getState();
    state.setError(outputData.getMessage());
    state.setMessage("");
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }
}

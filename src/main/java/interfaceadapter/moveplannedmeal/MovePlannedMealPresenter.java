package interfaceadapter.moveplannedmeal;

import interfaceadapter.mealplan.MealPlanPresenterHelper;
import interfaceadapter.mealplan.MealPlanState;
import interfaceadapter.mealplan.MealPlanViewModel;
import usecase.moveplannedmeal.MovePlannedMealOutputBoundary;
import usecase.moveplannedmeal.MovePlannedMealOutputData;

/** Presenter that updates the meal plan page after a meal is moved. */
public class MovePlannedMealPresenter implements MovePlannedMealOutputBoundary {

  private final MealPlanViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the meal plan view model
   */
  public MovePlannedMealPresenter(MealPlanViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(MovePlannedMealOutputData outputData) {
    MealPlanState state = viewModel.getState();
    MealPlanPresenterHelper.applyWeek(
        state, outputData.getWeek(), "Moved " + outputData.getMovedRecipeName() + ".");
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    MealPlanState state = viewModel.getState();
    state.setMessage("");
    state.setError(errorMessage);
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }
}

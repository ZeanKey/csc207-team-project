package interfaceadapter.loadmealplan;

import interfaceadapter.mealplan.MealPlanPresenterHelper;
import interfaceadapter.mealplan.MealPlanState;
import interfaceadapter.mealplan.MealPlanViewModel;
import java.util.List;
import usecase.loadmealplan.LoadMealPlanOutputBoundary;
import usecase.loadmealplan.LoadMealPlanOutputData;

/** Presenter that shows the loaded week on the meal plan page. */
public class LoadMealPlanPresenter implements LoadMealPlanOutputBoundary {

  private final MealPlanViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the meal plan view model
   */
  public LoadMealPlanPresenter(MealPlanViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(LoadMealPlanOutputData outputData) {
    MealPlanState state = viewModel.getState();
    MealPlanPresenterHelper.applyWeek(state, outputData.getWeek(), "");
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }

  /**
   * Shows an empty page with the error. The grid is cleared rather than left showing an older week,
   * so the user can't act on stale meals.
   *
   * @param errorMessage the message to show the user
   */
  @Override
  public void prepareFailView(String errorMessage) {
    MealPlanState state = viewModel.getState();
    state.setWeekStart(null);
    state.setSlots(List.of());
    state.setMessage("");
    state.setError(errorMessage);
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }
}

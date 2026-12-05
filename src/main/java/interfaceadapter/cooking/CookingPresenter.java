package interfaceadapter.cooking;

import java.util.List;
import usecase.completemeal.CompleteMealOutputBoundary;
import usecase.completemeal.CompleteMealOutputData;
import usecase.loadcookinghistory.LoadCookingHistoryInputBoundary;
import usecase.loadcookinghistory.LoadCookingHistoryInputBoundary.HistoryEntry;
import usecase.loaduncookedmeals.LoadUncookedMealsInputBoundary;
import usecase.loaduncookedmeals.LoadUncookedMealsInputBoundary.PendingMeal;
import usecase.preparechecklist.PrepareChecklistInputBoundary;
import usecase.preparechecklist.PrepareChecklistInputBoundary.ChecklistItem;

/** Translates cooking results into view model updates. */
public final class CookingPresenter
    implements LoadUncookedMealsInputBoundary.OutputBoundary,
        PrepareChecklistInputBoundary.OutputBoundary,
        CompleteMealOutputBoundary,
        LoadCookingHistoryInputBoundary.OutputBoundary {
  private final CookingViewModel viewModel;

  /** Creates a presenter that publishes cooking results to the given view model. */
  public CookingPresenter(CookingViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void showMeals(List<PendingMeal> meals) {
    viewModel.setMeals(meals);
    viewModel.setStatus(meals.isEmpty() ? "No meals to cook. Add one in Meal Plan." : "", false);
  }

  @Override
  public void showMealsError(String message) {
    viewModel.setMeals(List.of());
    viewModel.setStatus(message, false);
  }

  @Override
  public void showChecklist(List<ChecklistItem> items) {
    viewModel.setChecklist(items);
  }

  @Override
  public void showChecklistError(String message, boolean refreshRequired) {
    viewModel.setStatus(message, refreshRequired);
  }

  @Override
  public void prepareSuccessView(CompleteMealOutputData outputData) {
    viewModel.setStatus(outputData.message(), outputData.refreshRequired());
  }

  @Override
  public void prepareFailView(CompleteMealOutputData outputData) {
    viewModel.setStatus(outputData.message(), outputData.refreshRequired());
  }

  @Override
  public void showHistory(List<HistoryEntry> entries) {
    viewModel.setHistory(entries, entries.isEmpty() ? "No meals cooked yet." : "");
  }

  @Override
  public void showHistoryError(String message) {
    viewModel.setHistory(List.of(), message);
  }
}

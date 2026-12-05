package interfaceadapter.loadmealplan;

import java.time.LocalDate;
import usecase.loadmealplan.LoadMealPlanInputBoundary;
import usecase.loadmealplan.LoadMealPlanInputData;

/** Controller for loading the week shown on the meal plan page. */
public class LoadMealPlanController {

  private final LoadMealPlanInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the load meal plan interactor
   */
  public LoadMealPlanController(LoadMealPlanInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Loads the week containing the given day.
   *
   * @param date any day of the week to show
   */
  public void execute(LocalDate date) {
    interactor.execute(new LoadMealPlanInputData(date));
  }
}

package interfaceadapter.togglebought;

import java.time.LocalDate;
import usecase.togglebought.ToggleBoughtInputBoundary;
import usecase.togglebought.ToggleBoughtInputData;

/** Controller for toggling bought on a shopping item. */
public class ToggleBoughtController {

  private final ToggleBoughtInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the toggle interactor
   */
  public ToggleBoughtController(ToggleBoughtInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Toggles the bought flag for one ingredient.
   *
   * @param weekStart the Monday that starts the week
   * @param ingredientName the ingredient display name
   */
  public void execute(LocalDate weekStart, String ingredientName) {
    interactor.execute(new ToggleBoughtInputData(weekStart, ingredientName));
  }
}

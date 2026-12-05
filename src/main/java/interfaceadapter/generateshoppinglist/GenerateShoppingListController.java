package interfaceadapter.generateshoppinglist;

import usecase.generateshoppinglist.GenerateShoppingListInputBoundary;
import usecase.generateshoppinglist.GenerateShoppingListInputData;

/** Controller for generating a shopping list. */
public class GenerateShoppingListController {

  private final GenerateShoppingListInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the generate interactor
   */
  public GenerateShoppingListController(GenerateShoppingListInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Generates a shopping list for the current week. */
  public void execute() {
    interactor.execute(new GenerateShoppingListInputData());
  }
}

package interfaceadapter.addpantryitem;

import java.time.LocalDate;
import usecase.addpantryitem.AddPantryItemInputBoundary;
import usecase.addpantryitem.AddPantryItemInputData;

/** Submits an ingredient and its optional expiry date to the add use case. */
public final class AddPantryItemController {
  private final AddPantryItemInputBoundary interactor;

  /**
   * Creates the controller for adding pantry items.
   *
   * @param interactor the input boundary for the add use case
   */
  public AddPantryItemController(AddPantryItemInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Submits one ingredient from the add dialog.
   *
   * @param ingredientName the ingredient to add
   * @param expiryDate the optional expiry date
   */
  public void execute(String ingredientName, LocalDate expiryDate) {
    interactor.execute(new AddPantryItemInputData(ingredientName, expiryDate));
  }
}

package interfaceadapter.loadpantry;

import usecase.loadpantry.LoadPantryInputBoundary;
import usecase.loadpantry.LoadPantryInputData;

/** Loads the current inventory for the fridge page. */
public final class LoadPantryController {
  private final LoadPantryInputBoundary interactor;

  /** Connects the Fridge page to the inventory loading use case. */
  public LoadPantryController(LoadPantryInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Loads the saved fridge inventory. */
  public void execute() {
    interactor.execute(new LoadPantryInputData());
  }
}

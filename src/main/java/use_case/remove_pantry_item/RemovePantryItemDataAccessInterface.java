package use_case.remove_pantry_item;

import entity.Pantry;

/** Loads and saves the pantry for item removal. */
public interface RemovePantryItemDataAccessInterface {
  /** Loads the inventory before removal. */
  Pantry loadPantry();

  /** Saves the inventory after removal. */
  void savePantry(Pantry pantry);
}

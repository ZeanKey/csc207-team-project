package dataaccess;

import entity.Pantry;
import usecase.generateshoppinglist.PantryReader;

/** In-memory read-only pantry store used until the file DAO is ready. */
public class InMemoryPantryReader implements PantryReader {

  private Pantry pantry = new Pantry();

  @Override
  public Pantry getPantry() {
    return pantry;
  }

  /**
   * Seeds the pantry for demos and tests.
   *
   * @param pantry the pantry to store
   */
  public void seed(Pantry pantry) {
    this.pantry = pantry;
  }
}

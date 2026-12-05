package use_case.remove_pantry_item;

/** Identifies the pantry item to remove. */
public final class RemovePantryItemInputData {
  private final String ingredientName;

  /** Creates a removal request for the specified ingredient. */
  public RemovePantryItemInputData(String ingredientName) {
    this.ingredientName = ingredientName;
  }

  public String getIngredientName() {
    return ingredientName;
  }
}

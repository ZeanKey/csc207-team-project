package usecase.addpantryitem;

import java.util.List;

/** Supplies suggestions and membership checks from the same ingredient catalog. */
public interface FridgeIngredientCatalog extends AddPantryItemIngredientCatalog {
  /**
   * Returns known ingredient display names matching the current input.
   *
   * @param query the text entered in the add dialog
   * @return the suggestions to display
   */
  List<String> suggest(String query);
}

package use_case.load_shopping_list;

import entity.ShoppingList;

/**
 * Output data for loading a shopping list.
 */
public class LoadShoppingListOutputData {

    private final ShoppingList shoppingList;
    private final boolean empty;
    private final String message;
    private final boolean useCaseFailed;

    /**
     * Creates successful output data.
     *
     * @param shoppingList the list to show (never null)
     * @param empty true if there was no saved list
     */
    public LoadShoppingListOutputData(
            ShoppingList shoppingList, boolean empty) {
        this(shoppingList, empty, "", false);
    }

    /**
     * Creates output data.
     *
     * @param shoppingList the list to show, or null on failure
     * @param empty true if there was no saved list
     * @param message an info or error message
     * @param useCaseFailed true if the load failed
     */
    public LoadShoppingListOutputData(ShoppingList shoppingList,
                                      boolean empty,
                                      String message,
                                      boolean useCaseFailed) {
        this.shoppingList = shoppingList;
        this.empty = empty;
        this.message = message;
        this.useCaseFailed = useCaseFailed;
    }

    /**
     * Returns the shopping list.
     *
     * @return the shopping list
     */
    public ShoppingList getShoppingList() {
        return shoppingList;
    }

    /**
     * Returns whether the list was empty because nothing was saved.
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return empty;
    }

    /**
     * Returns the message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns whether the use case failed.
     *
     * @return true if failed
     */
    public boolean isUseCaseFailed() {
        return useCaseFailed;
    }
}

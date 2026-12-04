package use_case.remove_pantry_item;

/**
 * Reports the removed ingredient's display name and key, or a message on failure.
 */
public final class RemovePantryItemOutputData {
    private final String ingredientName;
    private final String ingredientKey;
    private final String message;
    private final boolean useCaseFailed;

    public RemovePantryItemOutputData(String ingredientName, String ingredientKey,
                                      String message, boolean useCaseFailed) {
        this.ingredientName = ingredientName;
        this.ingredientKey = ingredientKey;
        this.message = message;
        this.useCaseFailed = useCaseFailed;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public String getIngredientKey() {
        return ingredientKey;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUseCaseFailed() {
        return useCaseFailed;
    }
}

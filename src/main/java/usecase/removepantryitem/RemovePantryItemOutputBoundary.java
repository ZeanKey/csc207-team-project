package usecase.removepantryitem;

/** Reports whether a pantry item was removed. */
public interface RemovePantryItemOutputBoundary {
  /** Presents the saved removal to the Fridge page. */
  void prepareSuccessView(RemovePantryItemOutputData outputData);

  /** Presents a failed removal attempt. */
  void prepareFailView(RemovePantryItemOutputData outputData);
}

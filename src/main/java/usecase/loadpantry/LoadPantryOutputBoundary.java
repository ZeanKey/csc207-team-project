package usecase.loadpantry;

/** Output boundary for loading the pantry. */
public interface LoadPantryOutputBoundary {

  /**
   * Presents the loaded pantry.
   *
   * @param outputData the output data
   */
  void prepareSuccessView(LoadPantryOutputData outputData);
}

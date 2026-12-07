package use_case.complete_meal;

/** Presents the result of confirming a meal. */
public interface CompleteMealOutputBoundary {

    /**
     * Presents a saved completion and refreshes the pending meals.
     *
     * @param outputData the confirmation and reload request
     */
    void prepareSuccessView(CompleteMealOutputData outputData);

    /**
     * Presents a failure and refreshes the pending meals if requested.
     *
     * @param outputData the failure message and reload request
     */
    void prepareFailView(CompleteMealOutputData outputData);
}

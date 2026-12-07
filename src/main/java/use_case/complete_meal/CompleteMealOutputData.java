package use_case.complete_meal;

/**
 * The outcome displayed after a confirmation attempt.
 *
 * @param message the result to display
 * @param refreshRequired whether to reload the pending meal list
 */
public record CompleteMealOutputData(String message, boolean refreshRequired) {
}

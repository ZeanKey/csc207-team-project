package use_case.load_cooking_history;

import entity.CookingRecord;
import java.time.LocalDate;
import java.util.List;

/** Loads completed meals for the history page. */
public interface LoadCookingHistoryInputBoundary {
  /** Loads the user's cooking history. */
  void execute();

  /** Reads the saved cooking records. */
  interface DataAccess {
    List<CookingRecord> loadHistory();
  }

  /** Presents history entries or a loading error. */
  interface OutputBoundary {
    void showHistory(List<HistoryEntry> entries);

    void showHistoryError(String message);
  }

  /** The details displayed for each completed meal. */
  record HistoryEntry(LocalDate cookedOn, String recipeName) {}
}

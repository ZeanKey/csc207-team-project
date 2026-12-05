package app;

import dataaccess.SharedCookingDataAccessObject;
import dataaccess.SharedCookingDataAccessObject.HistoryStore;
import interfaceadapter.cooking.CookingController;
import interfaceadapter.cooking.CookingPresenter;
import interfaceadapter.cooking.CookingViewModel;
import java.awt.CardLayout;
import java.time.Clock;
import javax.swing.JPanel;
import usecase.completemeal.CompleteMealDataAccessInterface;
import usecase.completemeal.CompleteMealInteractor;
import usecase.loadcookinghistory.LoadCookingHistoryInputBoundary;
import usecase.loadcookinghistory.LoadCookingHistoryInteractor;
import usecase.loaduncookedmeals.LoadUncookedMealsInputBoundary;
import usecase.loaduncookedmeals.LoadUncookedMealsInteractor;
import usecase.moveplannedmeal.MovePlannedMealDataAccessInterface;
import usecase.preparechecklist.PrepareChecklistInputBoundary;
import usecase.preparechecklist.PrepareChecklistInteractor;
import usecase.updatestocklevel.UpdateStockLevelDataAccessInterface;
import view.CookView;
import view.CookingHistoryView;

/** Builds the Cook and History screens for the demo or shared Swing application. */
public final class CookingScreens extends JPanel {
  private static final String COOK = "cook";
  private static final String HISTORY = "history";
  private final CardLayout cards = new CardLayout();
  private final CookView cookView;

  /** Pass the application's existing plan and pantry stores when wiring Cooking. */
  public CookingScreens(
      MovePlannedMealDataAccessInterface mealPlans,
      UpdateStockLevelDataAccessInterface pantry,
      HistoryStore history,
      Clock clock) {
    this(new SharedCookingDataAccessObject(mealPlans, pantry, history), clock);
  }

  private CookingScreens(SharedCookingDataAccessObject store, Clock clock) {
    this(store, store, store, store, clock);
  }

  CookingScreens(
      LoadUncookedMealsInputBoundary.DataAccess meals,
      PrepareChecklistInputBoundary.DataAccess checklist,
      CompleteMealDataAccessInterface completion,
      LoadCookingHistoryInputBoundary.DataAccess history,
      Clock clock) {
    final CookingViewModel model = new CookingViewModel();
    final CookingPresenter presenter = new CookingPresenter(model);
    final CookingController controller =
        new CookingController(
            new LoadUncookedMealsInteractor(meals, presenter, clock),
            new PrepareChecklistInteractor(checklist, presenter),
            new CompleteMealInteractor(completion, presenter, clock),
            new LoadCookingHistoryInteractor(history, presenter));

    setLayout(cards);
    final CookingHistoryView historyView = new CookingHistoryView(model, controller, this::onShown);
    cookView =
        new CookView(
            model,
            controller,
            () -> {
              cards.show(this, HISTORY);
              historyView.onShown();
            });
    add(cookView, COOK);
    add(historyView, HISTORY);
  }

  /** Reloads the pending list when the user opens Cooking. */
  public void onShown() {
    cards.show(this, COOK);
    cookView.onShown();
  }
}

package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.add_to_meal_plan.AddToMealPlanController;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeDetailViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

/**
 * The recipe details page: a "Back" button above a {@link RecipeDetailPanel}.
 * Any use case can fill its view model with its own presenter and switch to
 * {@link RecipeDetailViewModel#VIEW_NAME}. "Back" returns to the page named
 * in the state. When the recipe was opened with a snapshot handle and an
 * "Add to plan" controller is set, the page also lets the user add it to a
 * slot of the current week (use case 1c). Pages that only need the recipe
 * content, such as a side panel, embed a {@link RecipeDetailPanel} instead.
 */
public final class RecipeDetailView extends JPanel implements RecipeDetailViewModelListener {
    private static final String BACK_BUTTON_TEXT = "Back";
    private static final String ADD_LABEL_TEXT = "Add to plan:";
    private static final String ADD_BUTTON_TEXT = "Add to plan";
    private static final String[] MEALS = {"Breakfast", "Lunch", "Dinner"};
    private static final int IMAGE_WIDTH = 320;
    private static final int IMAGE_HEIGHT = 240;
    private static final int LAYOUT_GAP = 8;
    private static final int PAGE_PADDING = 12;

    private final RecipeDetailViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final JButton back = new JButton(BACK_BUTTON_TEXT);
    private final RecipeDetailPanel content = new RecipeDetailPanel(IMAGE_WIDTH, IMAGE_HEIGHT);
    private final JComboBox<String> day = new JComboBox<>(dayNames());
    private final JComboBox<String> meal = new JComboBox<>(MEALS);
    private final JButton addToPlan = new JButton(ADD_BUTTON_TEXT);
    private final JPanel addControls =
            new JPanel(new FlowLayout(FlowLayout.TRAILING, LAYOUT_GAP, 0));
    private AddToMealPlanController addToMealPlanController;

    /**
     * Creates the details page and starts listening to its view model.
     *
     * @param viewModel the model supplying the recipe details
     * @param viewManagerModel the model used to return to the previous page
     * @throws NullPointerException if either model is null
     */
    public RecipeDetailView(RecipeDetailViewModel viewModel, ViewManagerModel viewManagerModel) {
        super(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        this.viewModel = Objects.requireNonNull(viewModel);
        this.viewManagerModel = Objects.requireNonNull(viewManagerModel);
        this.viewModel.addListener(this);
        setBorder(BorderFactory.createEmptyBorder(
                PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));

        back.addActionListener(event -> goBack());
        addToPlan.addActionListener(event -> addToPlan());
        addControls.add(new JLabel(ADD_LABEL_TEXT));
        addControls.add(day);
        addControls.add(meal);
        addControls.add(addToPlan);
        final JPanel navigation = new JPanel(new BorderLayout(LAYOUT_GAP, 0));
        navigation.add(back, BorderLayout.WEST);
        navigation.add(addControls, BorderLayout.EAST);
        add(navigation, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        refresh();
    }

    /**
     * Redraws the page from the view model, on the Swing thread.
     */
    @Override
    public void stateChanged() {
        if (SwingUtilities.isEventDispatchThread()) {
            refresh();
        }
        else {
            SwingUtilities.invokeLater(this::refresh);
        }
    }

    /**
     * Sets the controller that adds the shown recipe to the meal plan. Without
     * it, the "Add to plan" controls stay hidden.
     *
     * @param controller the add to meal plan controller, or null to hide the controls
     */
    public void setAddToMealPlanController(AddToMealPlanController controller) {
        this.addToMealPlanController = controller;
        refresh();
    }

    private void addToPlan() {
        final AddToMealPlanController controller = addToMealPlanController;
        if (controller != null) {
            controller.execute(viewModel.getState().getSnapshotHandle(),
                    DayOfWeek.of(day.getSelectedIndex() + 1),
                    ((String) meal.getSelectedItem()).toUpperCase(Locale.ROOT));
        }
    }

    private static String[] dayNames() {
        final String[] names = new String[DayOfWeek.values().length];
        for (DayOfWeek value : DayOfWeek.values()) {
            names[value.getValue() - 1] = value.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        }
        return names;
    }

    private void goBack() {
        final String returnView = viewModel.getState().getReturnViewName();
        if (!returnView.isEmpty()) {
            viewManagerModel.setState(returnView);
            viewManagerModel.firePropertyChanged();
        }
    }

    private void refresh() {
        final RecipeDetailState state = viewModel.getState();
        back.setEnabled(!state.getReturnViewName().isEmpty());
        addControls.setVisible(addToMealPlanController != null
                && !state.getSnapshotHandle().isEmpty());
        content.display(state);
    }
}

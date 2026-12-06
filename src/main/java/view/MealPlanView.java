package view;

import interface_adapter.load_meal_plan.LoadMealPlanController;
import interface_adapter.meal_plan.MealPlanSlotViewData;
import interface_adapter.meal_plan.MealPlanState;
import interface_adapter.meal_plan.MealPlanViewModel;
import interface_adapter.move_planned_meal.MovePlannedMealController;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.remove_planned_meal.RemovePlannedMealController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The meal plan page (use case 3): a 7 x 3 grid of the current week and a side
 * panel for the selected meal, with Remove and Move. The side panel shows the
 * planned recipe's picture, category and area, ingredients and instructions.
 */
public class MealPlanView extends JPanel implements MealPlanViewModel.MealPlanViewModelListener {

    private static final String[] MEAL_TYPES = {"BREAKFAST", "LUNCH", "DINNER"};
    private static final Color SELECTED_BORDER = new Color(0x2F6FDE);
    private static final Color MOVE_TARGET = new Color(0xE3F4E1);
    private static final Color COOKED = new Color(0xEDEDED);
    private static final DateTimeFormatter WEEK_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    /** Columns of the grid: the meal name column plus one column per day. */
    private static final int GRID_COLUMNS = 8;
    /** Gap in pixels between cells and between small parts of the page. */
    private static final int GAP = 4;
    /** Gap in pixels between the main areas of the page. */
    private static final int PAGE_GAP = 8;
    /** Empty space in pixels around the whole page. */
    private static final int PAGE_PADDING = 12;
    private static final float TITLE_FONT_SIZE = 18f;
    private static final float SELECTED_TITLE_FONT_SIZE = 14f;
    private static final int SIDE_PANEL_WIDTH = 300;
    private static final int RECIPE_IMAGE_WIDTH = 260;
    private static final int RECIPE_IMAGE_HEIGHT = 180;

    private final MealPlanViewModel viewModel;
    private final LoadMealPlanController loadController;
    private final RemovePlannedMealController removeController;
    private final MovePlannedMealController moveController;

    private final JLabel weekLabel = new JLabel(" ");
    private final JPanel grid =
            new JPanel(new GridLayout(MEAL_TYPES.length, GRID_COLUMNS, GAP, GAP));
    private final List<JButton> cellButtons = new ArrayList<>();
    private final JLabel selectedTitle = new JLabel("Select a meal");
    private final JLabel selectedStatus = new JLabel(" ");
    private final RecipeDetailPanel recipePanel =
            new RecipeDetailPanel(RECIPE_IMAGE_WIDTH, RECIPE_IMAGE_HEIGHT);
    private final RecipeDetailState noRecipe = new RecipeDetailState();
    private final JButton removeButton = new JButton("Remove");
    private final JButton moveButton = new JButton("Move");
    private final JButton cancelMoveButton = new JButton("Cancel move");
    private final JLabel messageLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    private DayOfWeek selectedDay;
    private String selectedMealType;
    private MealPlanSlotViewData moveSource;
    private MealPlanSlotViewData pendingMoveTarget;
    private RecipeDetailState shownRecipe;

    /**
     * Creates the meal plan page.
     *
     * @param viewModel the meal plan view model
     * @param loadController loads the week (3a)
     * @param removeController removes a meal (3b)
     * @param moveController moves a meal (3b)
     */
    public MealPlanView(MealPlanViewModel viewModel,
                        LoadMealPlanController loadController,
                        RemovePlannedMealController removeController,
                        MovePlannedMealController moveController) {
        this.viewModel = viewModel;
        this.loadController = loadController;
        this.removeController = removeController;
        this.moveController = moveController;

        setLayout(new BorderLayout(PAGE_GAP, PAGE_GAP));
        setBorder(BorderFactory.createEmptyBorder(
                PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));

        JLabel title = new JLabel("Meal Plan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(weekLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel dayHeaders = new JPanel(new GridLayout(1, GRID_COLUMNS, GAP, GAP));
        dayHeaders.add(new JLabel(""));
        for (DayOfWeek day : DayOfWeek.values()) {
            dayHeaders.add(centeredBold(day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)));
        }
        JPanel week = new JPanel(new BorderLayout(GAP, GAP));
        week.add(dayHeaders, BorderLayout.NORTH);
        week.add(grid, BorderLayout.CENTER);
        add(week, BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);

        errorLabel.setForeground(Color.RED.darker());
        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(messageLabel);
        bottom.add(errorLabel);
        add(bottom, BorderLayout.SOUTH);

        removeButton.addActionListener(event -> removeSelected());
        moveButton.addActionListener(event -> startMove());
        cancelMoveButton.addActionListener(event -> cancelMove());

        viewModel.addListener(this);
        refreshFromState(viewModel.getState());
    }

    /**
     * Reloads the current week. Call this every time the page becomes visible.
     */
    public void onShown() {
        moveSource = null;
        pendingMoveTarget = null;
        loadController.execute(LocalDate.now());
    }

    @Override
    public void stateChanged() {
        MealPlanState state = viewModel.getState();
        if (pendingMoveTarget != null && state.getError().isEmpty()) {
            selectedDay = pendingMoveTarget.getDay();
            selectedMealType = pendingMoveTarget.getMealType();
        }
        pendingMoveTarget = null;
        refreshFromState(state);
    }

    private JPanel buildSidePanel() {
        selectedTitle.setFont(
                selectedTitle.getFont().deriveFont(Font.BOLD, SELECTED_TITLE_FONT_SIZE));
        selectedStatus.setForeground(Color.DARK_GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(selectedTitle);
        header.add(selectedStatus);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
        buttons.add(removeButton);
        buttons.add(moveButton);
        buttons.add(cancelMoveButton);

        JPanel side = new JPanel(new BorderLayout(GAP, GAP));
        side.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, 0));
        side.setBorder(BorderFactory.createTitledBorder("Selected meal"));
        side.add(header, BorderLayout.NORTH);
        side.add(recipePanel, BorderLayout.CENTER);
        side.add(buttons, BorderLayout.SOUTH);
        return side;
    }

    private void refreshFromState(MealPlanState state) {
        LocalDate weekStart = state.getWeekStart();
        weekLabel.setText(weekStart == null ? " " : "Week of " + weekStart.format(WEEK_FORMAT));
        rebuildGrid(state.getSlots());
        refreshSidePanel(findSlot(state.getSlots(), selectedDay, selectedMealType));
        if (moveSource != null) {
            messageLabel.setText("Click an empty slot to move "
                    + moveSource.getRecipeName() + " there.");
        }
        else {
            messageLabel.setText(blankToSpace(state.getMessage()));
        }
        errorLabel.setText(blankToSpace(state.getError()));
        revalidate();
        repaint();
    }

    private void rebuildGrid(List<MealPlanSlotViewData> slots) {
        grid.removeAll();
        cellButtons.clear();
        for (String mealType : MEAL_TYPES) {
            grid.add(centeredBold(capitalize(mealType)));
            for (DayOfWeek day : DayOfWeek.values()) {
                MealPlanSlotViewData slot = findSlot(slots, day, mealType);
                if (slot == null) {
                    slot = new MealPlanSlotViewData(day, mealType, "", false, List.of());
                }
                grid.add(createCell(slot));
            }
        }
    }

    private JButton createCell(MealPlanSlotViewData slot) {
        JButton cell = new JButton(cellText(slot));
        cell.setFocusPainted(false);
        cell.setToolTipText(describeSlot(slot));
        if (moveSource != null && !slot.isFilled()) {
            cell.setBackground(MOVE_TARGET);
        }
        else if (slot.isCooked()) {
            cell.setBackground(COOKED);
        }
        if (slot.getDay() == selectedDay && slot.getMealType().equals(selectedMealType)) {
            cell.setBorder(BorderFactory.createLineBorder(SELECTED_BORDER, 2));
        }
        cell.addActionListener(event -> cellClicked(slot));
        cellButtons.add(cell);
        return cell;
    }

    private void cellClicked(MealPlanSlotViewData slot) {
        LocalDate weekStart = viewModel.getState().getWeekStart();
        if (moveSource != null && weekStart != null) {
            MealPlanSlotViewData source = moveSource;
            moveSource = null;
            pendingMoveTarget = slot;
            moveController.execute(weekStart, source.getDay(), source.getMealType(),
                    slot.getDay(), slot.getMealType());
            return;
        }
        selectedDay = slot.getDay();
        selectedMealType = slot.getMealType();
        refreshFromState(viewModel.getState());
    }

    private void removeSelected() {
        LocalDate weekStart = viewModel.getState().getWeekStart();
        if (weekStart != null && selectedDay != null) {
            moveSource = null;
            removeController.execute(weekStart, selectedDay, selectedMealType);
        }
    }

    private void startMove() {
        MealPlanSlotViewData selected =
                findSlot(viewModel.getState().getSlots(), selectedDay, selectedMealType);
        if (selected != null && selected.isFilled()) {
            moveSource = selected;
            viewModel.getState().setError("");
            refreshFromState(viewModel.getState());
        }
    }

    private void cancelMove() {
        moveSource = null;
        refreshFromState(viewModel.getState());
    }

    private void refreshSidePanel(MealPlanSlotViewData selected) {
        boolean filled = selected != null && selected.isFilled();
        if (selected == null) {
            selectedTitle.setText("Select a meal");
            selectedStatus.setText(" ");
        }
        else if (!filled) {
            selectedTitle.setText("Empty slot");
            selectedStatus.setText(describeSlot(selected));
        }
        else {
            // The recipe panel below shows the recipe name, so the header names the slot.
            selectedTitle.setText(describeSlot(selected));
            selectedStatus.setText(selected.isCooked() ? "Cooked" : "Not cooked yet");
        }
        showRecipe(filled ? selected.getRecipeDetails() : noRecipe);
        boolean moving = moveSource != null;
        removeButton.setEnabled(filled);
        moveButton.setEnabled(filled);
        removeButton.setVisible(!moving);
        moveButton.setVisible(!moving);
        cancelMoveButton.setVisible(moving);
    }

    /**
     * Shows a recipe in the side panel. The panel reloads the picture every time
     * it is filled, so it is only refilled when a different recipe is shown.
     *
     * @param details the recipe to show; an empty name clears the panel
     */
    private void showRecipe(RecipeDetailState details) {
        if (details != shownRecipe) {
            shownRecipe = details;
            recipePanel.display(details);
        }
    }

    private static String describeSlot(MealPlanSlotViewData slot) {
        return capitalize(slot.getMealType()) + ", "
                + slot.getDay().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    private static MealPlanSlotViewData findSlot(List<MealPlanSlotViewData> slots,
                                                 DayOfWeek day, String mealType) {
        for (MealPlanSlotViewData slot : slots) {
            if (slot.getDay() == day && slot.getMealType().equals(mealType)) {
                return slot;
            }
        }
        return null;
    }

    private static String cellText(MealPlanSlotViewData slot) {
        if (!slot.isFilled()) {
            return "-";
        }
        String name = escapeHtml(slot.getRecipeName());
        String cooked = slot.isCooked() ? "<br><small>cooked</small>" : "";
        return "<html><center>" + name + cooked + "</center></html>";
    }

    private static JLabel centeredBold(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }

    private static String capitalize(String upperCase) {
        return upperCase.charAt(0) + upperCase.substring(1).toLowerCase(Locale.ENGLISH);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String blankToSpace(String text) {
        if (text == null || text.isBlank()) {
            return " ";
        }
        return text;
    }

    /**
     * Returns the 21 meal cell buttons row by row: breakfasts Monday to Sunday,
     * then lunches, then dinners. Used by tests.
     *
     * @return the cell buttons
     */
    List<JButton> getCellButtons() {
        return cellButtons;
    }

    JButton getRemoveButton() {
        return removeButton;
    }

    JButton getMoveButton() {
        return moveButton;
    }

    JButton getCancelMoveButton() {
        return cancelMoveButton;
    }

    JLabel getSelectedTitle() {
        return selectedTitle;
    }

    JLabel getSelectedStatus() {
        return selectedStatus;
    }

    RecipeDetailPanel getRecipePanel() {
        return recipePanel;
    }

    JLabel getMessageLabel() {
        return messageLabel;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }
}

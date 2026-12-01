package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import entity.StockLevel;
import interface_adapter.load_pantry.LoadPantryController;
import interface_adapter.pantry.PantryItemViewData;
import interface_adapter.pantry.PantryViewModel;
import interface_adapter.remove_pantry_item.RemovePantryItemController;
import interface_adapter.update_stock_level.UpdateStockLevelController;

/**
 * Shows the saved fridge inventory and highlights items nearing expiry.
 */
public final class PantryView extends JPanel {
    private static final String EXPIRING_SOON = "Expiring soon";
    private static final String STOCK_UPDATE_ERROR = "Could not update the fridge inventory.";

    private final PantryViewModel viewModel;
    private final LoadPantryController loadController;
    private final PantryTableModel tableModel = new PantryTableModel();
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton addButton = new JButton();

    /**
     * Creates a read-only fridge page.
     *
     * @param viewModel the inventory shown by the page
     * @param loadController the controller for loading the saved inventory
     */
    public PantryView(PantryViewModel viewModel, LoadPantryController loadController) {
        this(viewModel, loadController, null);
    }

    /**
     * Creates the fridge page with stock controls when a controller is supplied.
     *
     * @param viewModel the inventory shown by the page
     * @param loadController the controller for loading the saved inventory
     * @param updateController the stock update controller, or null for read-only mode
     */
    public PantryView(PantryViewModel viewModel, LoadPantryController loadController,
                      UpdateStockLevelController updateController) {
        this(viewModel, loadController, updateController, null);
    }

    /**
     * Creates the fridge page with the supplied item actions.
     *
     * @param viewModel the inventory shown by the page
     * @param loadController the controller for loading the saved inventory
     * @param updateController the stock update controller, or null to hide stock actions
     * @param removeController the remove controller, or null to hide the remove action
     */
    public PantryView(PantryViewModel viewModel, LoadPantryController loadController,
                      UpdateStockLevelController updateController,
                      RemovePantryItemController removeController) {
        super(new BorderLayout(8, 8));
        this.viewModel = viewModel;
        this.loadController = loadController;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        final JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(table.getColumnCount() - 1)
                .setCellRenderer(new ExpiryStatusRenderer());

        final JLabel heading = new JLabel("Fridge");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        heading.setLabelFor(table);

        addButton.setVisible(false);
        final JPanel titleArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleArea.add(heading);
        titleArea.add(addButton);
        final JPanel header = new JPanel(new BorderLayout());
        header.add(titleArea, BorderLayout.WEST);
        if (updateController != null || removeController != null) {
            header.add(createItemControls(table, updateController, removeController),
                    BorderLayout.EAST);
        }
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        viewModel.addListener(this::refreshRows);
        refreshRows();
    }

    /**
     * Adds the action for opening the ingredient chooser.
     *
     * @param action the action that opens the add dialog
     */
    public void enableAdding(Runnable action) {
        addButton.setAction(new AbstractAction("Add") {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
        addButton.setVisible(true);
    }

    /**
     * Shows that the ingredient catalog is loading and prevents repeated requests.
     *
     * @param loading whether a catalog request is in progress
     */
    public void setAddLoading(boolean loading) {
        addButton.setEnabled(!loading);
        addButton.setText(loading ? "Loading ingredients…" : "Add");
    }

    /**
     * Reloads the inventory whenever the fridge page becomes visible.
     */
    public void onShown() {
        try {
            loadController.execute();
        }
        catch (IllegalStateException exception) {
            statusLabel.setText("Could not load the fridge inventory.");
        }
    }

    private void refreshRows() {
        final List<PantryItemViewData> items = viewModel.getItems();
        tableModel.updateItems(items);
        final String error = viewModel.getError();
        if (error.isEmpty()) {
            statusLabel.setText(items.isEmpty() ? "No ingredients in the fridge." : " ");
        }
        else {
            statusLabel.setText(error);
        }
    }

    private JPanel createItemControls(JTable table, UpdateStockLevelController updateController,
                                      RemovePantryItemController removeController) {
        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (updateController != null) {
            controls.add(itemButton(table, "Mark enough",
                    key -> updateController.execute(key, StockLevel.ENOUGH), STOCK_UPDATE_ERROR));
            controls.add(itemButton(table, "Mark running low",
                    key -> updateController.execute(key, StockLevel.LOW), STOCK_UPDATE_ERROR));
        }
        if (removeController != null) {
            controls.add(itemButton(table, "Remove", removeController::execute,
                    "Could not remove the fridge item."));
        }

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            final boolean hasSelection = table.getSelectedRow() >= 0;
            for (Component button : controls.getComponents()) {
                button.setEnabled(hasSelection);
            }
        });
        return controls;
    }

    private JButton itemButton(JTable table, String label, Consumer<String> action,
                               String failureMessage) {
        final JButton button = new JButton(label);
        button.setEnabled(false);
        button.addActionListener(event -> applyToSelectedItem(table, action, failureMessage));
        return button;
    }

    private void applyToSelectedItem(JTable table, Consumer<String> action, String failureMessage) {
        final int selection = table.getSelectedRow();
        if (selection < 0) {
            return;
        }

        final int row = table.convertRowIndexToModel(selection);
        final String ingredientKey = tableModel.getItem(row).ingredientKey();
        try {
            action.accept(ingredientKey);
        }
        catch (IllegalStateException exception) {
            statusLabel.setText(failureMessage);
        }
    }

    private static final class PantryTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {
            "Ingredient", "Expiry date", "Stock level", "Expiry status"
        };

        private List<PantryItemViewData> items = List.of();

        private void updateItems(List<PantryItemViewData> items) {
            this.items = items;
            fireTableDataChanged();
        }

        private PantryItemViewData getItem(int row) {
            return items.get(row);
        }

        @Override
        public int getRowCount() {
            return items.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            final PantryItemViewData item = getItem(row);
            return switch (column) {
                case 0 -> item.displayName();
                case 1 -> item.expiryDate() == null ? "—" : item.expiryDate().toString();
                case 2 -> switch (item.stockLevel()) {
                    case ENOUGH -> "Enough";
                    case LOW -> "Running low";
                };
                case 3 -> expiryStatus(item);
                default -> throw new IndexOutOfBoundsException(column);
            };
        }

        private static String expiryStatus(PantryItemViewData item) {
            if (item.expired()) {
                return "Expired";
            }
            return item.expiringSoon() ? EXPIRING_SOON : "";
        }
    }

    private static final class ExpiryStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            final Component cell = super.getTableCellRendererComponent(
                    table, value, selected, hasFocus, row, column);
            final Font font = table.getFont();
            cell.setFont(EXPIRING_SOON.equals(value) ? font.deriveFont(Font.BOLD) : font);
            return cell;
        }
    }
}

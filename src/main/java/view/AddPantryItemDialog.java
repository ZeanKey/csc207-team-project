package view;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import interface_adapter.add_pantry_item.AddPantryItemController;
import interface_adapter.add_pantry_item.AddPantryItemViewModel;

/**
 * Lets the user choose a known ingredient and save it with an optional expiry date.
 */
public final class AddPantryItemDialog extends JPanel {
    private final AddPantryItemController controller;
    private final AddPantryItemViewModel viewModel;
    private final Function<String, List<String>> suggestIngredients;
    private final JTextField query = new JTextField(24);
    private final JTextField expiry = new JTextField(24);
    private final DefaultListModel<String> choices = new DefaultListModel<>();
    private final JList<String> ingredients = new JList<>(choices);
    private final JButton saveButton = new JButton("Save");
    private final JLabel feedback = new JLabel(" ");
    private boolean saved;

    /**
     * Shows a modal add dialog and waits for it to close.
     *
     * @param owner the parent window
     * @param controller the save controller
     * @param viewModel the save result model
     * @param suggestIngredients a lookup against the loaded ingredient catalog
     * @return whether an ingredient was saved
     */
    public static boolean showDialog(Window owner, AddPantryItemController controller,
                                     AddPantryItemViewModel viewModel,
                                     Function<String, List<String>> suggestIngredients) {
        final AddPantryItemDialog content =
                new AddPantryItemDialog(controller, viewModel, suggestIngredients);
        content.open(owner);
        return content.saved;
    }

    /**
     * Shows this form in a modal window.
     *
     * @param owner the parent window
     */
    public void open(Window owner) {
        final JDialog dialog = new JDialog(owner, "Add ingredient",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(this);
        dialog.getRootPane().setDefaultButton(saveButton);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    /**
     * Creates the form for a single add attempt.
     *
     * @param controller the save controller
     * @param viewModel the save result model
     * @param suggestIngredients a lookup against the loaded ingredient catalog
     */
    public AddPantryItemDialog(AddPantryItemController controller,
                               AddPantryItemViewModel viewModel,
                               Function<String, List<String>> suggestIngredients) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        this.viewModel = viewModel;
        this.suggestIngredients = suggestIngredients;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        ingredients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ingredients.setVisibleRowCount(5);
        ingredients.getAccessibleContext().setAccessibleName("Ingredient suggestions");
        ingredients.addListSelectionListener(
                event -> saveButton.setEnabled(!ingredients.isSelectionEmpty()));
        saveButton.setEnabled(false);
        saveButton.addActionListener(event -> saveSelection());

        final JPanel search = new JPanel(new BorderLayout(0, 4));
        search.add(labeledField("Search ingredients", query), BorderLayout.NORTH);
        search.add(new JScrollPane(ingredients), BorderLayout.CENTER);
        final JPanel form = new JPanel(new BorderLayout(0, 8));
        form.add(search, BorderLayout.CENTER);
        form.add(labeledField("Expiry date (optional, YYYY-MM-DD)", expiry), BorderLayout.SOUTH);
        add(form, BorderLayout.CENTER);

        final JButton cancel = new JButton("Cancel");
        cancel.addActionListener(event -> closeDialog());
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(saveButton);
        final JPanel footer = new JPanel(new BorderLayout());
        feedback.getAccessibleContext().setAccessibleName("Save feedback");
        footer.add(feedback, BorderLayout.CENTER);
        footer.add(buttons, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        query.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshChoices();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshChoices();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshChoices();
            }
        });
    }

    private void refreshChoices() {
        ingredients.clearSelection();
        choices.clear();
        feedback.setText(" ");
        final String text = query.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        try {
            choices.addAll(suggestIngredients.apply(text));
            if (choices.isEmpty()) {
                feedback.setText("No matching ingredients.");
            }
        }
        catch (IllegalStateException exception) {
            feedback.setText("Could not load ingredient suggestions.");
        }
    }

    private void saveSelection() {
        final String ingredient = ingredients.getSelectedValue();
        if (ingredient == null) {
            return;
        }

        final LocalDate expiryDate;
        final String dateText = expiry.getText().trim();
        try {
            expiryDate = dateText.isEmpty() ? null : LocalDate.parse(dateText);
        }
        catch (DateTimeParseException exception) {
            feedback.setText("Enter a valid date in YYYY-MM-DD format.");
            return;
        }

        try {
            controller.execute(ingredient, expiryDate);
        }
        catch (IllegalStateException exception) {
            feedback.setText("Could not save the fridge item.");
            return;
        }

        final AddPantryItemViewModel.State result = viewModel.getState();
        if (result.saved()) {
            saved = true;
            feedback.setText(" ");
            closeDialog();
        }
        else {
            feedback.setText(result.error());
        }
    }

    private void closeDialog() {
        final Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
    }

    private static JPanel labeledField(String text, JTextField field) {
        final JLabel label = new JLabel(text);
        label.setLabelFor(field);
        final JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }
}

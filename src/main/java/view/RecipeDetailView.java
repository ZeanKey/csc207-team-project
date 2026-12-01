package view;

import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeDetailViewModelListener;
import interface_adapter.recipe_detail.RecipeIngredientViewData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Shows the details of one recipe: picture, name, category, area,
 * ingredients and instructions. It only displays its view model, so any page
 * can embed it and any use case can fill it.
 */
public final class RecipeDetailView extends JPanel implements RecipeDetailViewModelListener {
    private static final String LOADING_TEXT = "Loading recipe...";
    private static final String INGREDIENTS_TITLE = "Ingredients";
    private static final String INSTRUCTIONS_TITLE = "Instructions";
    private static final String SEPARATOR = " · ";
    private static final int IMAGE_WIDTH = 240;
    private static final int IMAGE_HEIGHT = 180;
    private static final int LAYOUT_GAP = 8;
    private static final float TITLE_FONT_SCALE = 1.5f;

    private final RecipeDetailViewModel viewModel;
    private final RecipeImageView image = new RecipeImageView(IMAGE_WIDTH, IMAGE_HEIGHT);
    private final JLabel name = new JLabel(" ");
    private final JLabel origin = new JLabel(" ");
    private final JPanel ingredients = new JPanel();
    private final JTextArea instructions = new JTextArea();
    private final JLabel message = new JLabel(" ");

    /**
     * Creates the details display and starts listening to its view model.
     *
     * @param viewModel the model supplying the recipe details
     * @throws NullPointerException if viewModel is null
     */
    public RecipeDetailView(RecipeDetailViewModel viewModel) {
        super(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        this.viewModel = Objects.requireNonNull(viewModel);
        this.viewModel.addListener(this);

        name.setFont(name.getFont().deriveFont(Font.BOLD, name.getFont().getSize2D() * TITLE_FONT_SCALE));
        final JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(name);
        heading.add(origin);
        final JPanel header = new JPanel(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        header.add(image, BorderLayout.WEST);
        header.add(heading, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        ingredients.setLayout(new BoxLayout(ingredients, BoxLayout.Y_AXIS));
        instructions.setEditable(false);
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        final JPanel body = new JPanel(new GridLayout(1, 2, LAYOUT_GAP, LAYOUT_GAP));
        body.add(titled(new JScrollPane(ingredients), INGREDIENTS_TITLE));
        body.add(titled(new JScrollPane(instructions), INSTRUCTIONS_TITLE));
        add(body, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        refresh();
    }

    /**
     * Clears the display and shows a loading message until the view model
     * next changes. Call this on Swing's event dispatch thread.
     */
    public void showLoading() {
        show(new RecipeDetailState(), LOADING_TEXT);
    }

    /**
     * Returns the error from the last attempt to fill this display.
     *
     * @return the error message, or an empty string if a recipe is shown
     */
    public String getLoadError() {
        final RecipeDetailState state = viewModel.getState();
        return state.getName().isEmpty() ? state.getMessage() : "";
    }

    /**
     * Redraws the display from the view model, on the Swing thread.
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

    private void refresh() {
        final RecipeDetailState state = viewModel.getState();
        show(state, state.getMessage());
    }

    private void show(RecipeDetailState state, String text) {
        name.setText(orSpace(state.getName()));
        final List<String> parts = new ArrayList<>();
        if (!state.getCategory().isEmpty()) {
            parts.add(state.getCategory());
        }
        if (!state.getArea().isEmpty()) {
            parts.add(state.getArea());
        }
        origin.setText(orSpace(String.join(SEPARATOR, parts)));
        ingredients.removeAll();
        for (RecipeIngredientViewData ingredient : state.getIngredients()) {
            final String line = ingredient.getMeasure().isEmpty()
                    ? ingredient.getName() : ingredient.getMeasure() + " " + ingredient.getName();
            ingredients.add(new JLabel(line));
        }
        ingredients.revalidate();
        ingredients.repaint();
        instructions.setText(state.getInstructions());
        instructions.setCaretPosition(0);
        message.setText(orSpace(text));
        image.setImage(toUri(state.getThumbnailUrl()));
    }

    private static JScrollPane titled(JScrollPane pane, String title) {
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private static String orSpace(String text) {
        return text.isEmpty() ? " " : text;
    }

    private static URI toUri(String url) {
        if (url.isEmpty()) {
            return null;
        }
        try {
            return URI.create(url);
        }
        catch (IllegalArgumentException exception) {
            return null;
        }
    }
}

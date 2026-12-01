package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeDetailViewModelListener;
import interface_adapter.recipe_detail.RecipeIngredientViewData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The recipe details page: picture, name, category, area, ingredients and
 * instructions. It only displays its view model, so any use case can fill it
 * with its own presenter and switch to {@link RecipeDetailViewModel#VIEW_NAME}.
 * "Back" returns to the page named in the state.
 */
public final class RecipeDetailView extends JPanel implements RecipeDetailViewModelListener {
    private static final String BACK_BUTTON_TEXT = "Back";
    private static final String INGREDIENTS_TITLE = "Ingredients";
    private static final String INSTRUCTIONS_TITLE = "Instructions";
    private static final String SEPARATOR = " · ";
    private static final int IMAGE_WIDTH = 240;
    private static final int IMAGE_HEIGHT = 180;
    private static final int LAYOUT_GAP = 8;
    private static final float TITLE_FONT_SCALE = 1.5f;
    private static final int PAGE_PADDING = 12;

    private final RecipeDetailViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final JButton back = new JButton(BACK_BUTTON_TEXT);
    private final RecipeImageView image = new RecipeImageView(IMAGE_WIDTH, IMAGE_HEIGHT);
    private final JLabel name = new JLabel(" ");
    private final JLabel origin = new JLabel(" ");
    private final JPanel ingredients = new JPanel();
    private final JTextArea instructions = new JTextArea();
    private final JLabel message = new JLabel(" ");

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
        setBorder(BorderFactory.createEmptyBorder(PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));

        back.addActionListener(event -> goBack());
        final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        navigation.add(back);

        name.setFont(name.getFont().deriveFont(Font.BOLD, name.getFont().getSize2D() * TITLE_FONT_SCALE));
        final JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(name);
        heading.add(origin);
        final JPanel header = new JPanel(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        header.add(navigation, BorderLayout.NORTH);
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
        message.setText(orSpace(state.getMessage()));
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

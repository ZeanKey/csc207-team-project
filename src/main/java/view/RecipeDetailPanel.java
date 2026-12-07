package view;

import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeIngredientViewData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows the content of one recipe, top to bottom: picture, name, category and
 * area, ingredients and instructions. It has no navigation and keeps no view
 * model, so any page can embed it, narrow or wide, and fill it with
 * {@link #display(RecipeDetailState)}.
 */
public final class RecipeDetailPanel extends JPanel {
    private static final String INGREDIENTS_TITLE = "Ingredients";
    private static final String INSTRUCTIONS_TITLE = "Instructions";
    private static final String SEPARATOR = " · ";
    private static final int GAP = 6;
    private static final int SCROLL_STEP = 16;
    private static final float NAME_FONT_SCALE = 1.4f;

    private final RecipeImageView image;
    private final JTextArea name = wrappingText();
    private final JTextArea origin = wrappingText();
    private final JLabel ingredientsTitle = sectionTitle(INGREDIENTS_TITLE);
    private final JTextArea ingredients = wrappingText();
    private final JLabel instructionsTitle = sectionTitle(INSTRUCTIONS_TITLE);
    private final JTextArea instructions = wrappingText();
    private final JLabel message = new JLabel(" ");

    /**
     * Creates an empty panel.
     *
     * @param imageWidth the picture's width in pixels
     * @param imageHeight the picture's height in pixels
     * @throws IllegalArgumentException if a dimension is not positive
     */
    public RecipeDetailPanel(int imageWidth, int imageHeight) {
        super(new BorderLayout(GAP, GAP));
        image = new RecipeImageView(imageWidth, imageHeight);
        image.setMaximumSize(new Dimension(imageWidth, imageHeight));
        name.setFont(name.getFont().deriveFont(
                Font.BOLD, name.getFont().getSize2D() * NAME_FONT_SCALE));

        final ContentPanel content = new ContentPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        for (JComponent part : new JComponent[] {image, name, origin, ingredientsTitle, ingredients,
                instructionsTitle, instructions}) {
            part.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(part);
        }
        final JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_STEP);
        add(scroll, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        display(new RecipeDetailState());
    }

    /**
     * Shows a recipe, or clears the panel when the state has no recipe name.
     * Call this on Swing's event dispatch thread.
     *
     * @param state the recipe to show
     */
    public void display(RecipeDetailState state) {
        final boolean hasRecipe = !state.getName().isEmpty();
        name.setText(state.getName());
        final List<String> parts = new ArrayList<>();
        if (!state.getCategory().isEmpty()) {
            parts.add(state.getCategory());
        }
        if (!state.getArea().isEmpty()) {
            parts.add(state.getArea());
        }
        origin.setText(String.join(SEPARATOR, parts));
        final List<String> lines = new ArrayList<>();
        for (RecipeIngredientViewData ingredient : state.getIngredients()) {
            lines.add(ingredient.getMeasure().isEmpty()
                    ? ingredient.getName() : ingredient.getMeasure() + " " + ingredient.getName());
        }
        ingredients.setText(String.join("\n", lines));
        instructions.setText(state.getInstructions());
        image.setVisible(hasRecipe);
        ingredientsTitle.setVisible(!lines.isEmpty());
        instructionsTitle.setVisible(!state.getInstructions().isEmpty());
        message.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
        image.setImage(toUri(state.getThumbnailUrl()));
        revalidate();
        repaint();
    }

    String getShownName() {
        return name.getText();
    }

    String getShownIngredients() {
        return ingredients.getText();
    }

    private static JTextArea wrappingText() {
        final JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFocusable(false);
        text.setFont(UIManager.getFont("Label.font"));
        text.setBorder(BorderFactory.createEmptyBorder(0, 0, GAP, 0));
        return text;
    }

    private static JLabel sectionTitle(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setBorder(BorderFactory.createEmptyBorder(GAP, 0, GAP / 2, 0));
        return label;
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

    /**
     * Keeps the content as wide as the visible area, so long text wraps
     * instead of scrolling sideways.
     */
    private static final class ContentPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation,
                                              int direction) {
            return SCROLL_STEP;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation,
                                               int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}

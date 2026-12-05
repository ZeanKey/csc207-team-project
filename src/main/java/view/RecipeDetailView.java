package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeDetailViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Objects;

/**
 * The recipe details page: a "Back" button above a {@link RecipeDetailPanel}.
 * Any use case can fill its view model with its own presenter and switch to
 * {@link RecipeDetailViewModel#VIEW_NAME}. "Back" returns to the page named
 * in the state. Pages that only need the recipe content, such as a side
 * panel, embed a {@link RecipeDetailPanel} instead.
 */
public final class RecipeDetailView extends JPanel implements RecipeDetailViewModelListener {
    private static final String BACK_BUTTON_TEXT = "Back";
    private static final int IMAGE_WIDTH = 320;
    private static final int IMAGE_HEIGHT = 240;
    private static final int LAYOUT_GAP = 8;
    private static final int PAGE_PADDING = 12;

    private final RecipeDetailViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final JButton back = new JButton(BACK_BUTTON_TEXT);
    private final RecipeDetailPanel content = new RecipeDetailPanel(IMAGE_WIDTH, IMAGE_HEIGHT);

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
        content.display(state);
    }
}

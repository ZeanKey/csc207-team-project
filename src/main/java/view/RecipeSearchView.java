package view;

import interface_adapter.search_recipes.RecipeSearchResultViewData;
import interface_adapter.search_recipes.SearchRecipesController;
import interface_adapter.search_recipes.SearchRecipesState;
import interface_adapter.search_recipes.SearchRecipesViewModel;
import interface_adapter.search_recipes.SearchRecipesViewModelListener;
import interface_adapter.view_recipe.ViewRecipeController;
import use_case.search_recipes.RecipeSearchType;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * The View for the Recipes page: a search form and the list of results.
 * Choosing a result opens its details on the same page, with a way back to
 * the results. If the recipe cannot be opened, the page stays on the results
 * and shows the error there.
 */
public final class RecipeSearchView extends JPanel implements SearchRecipesViewModelListener {
    private static final String SEARCH_BUTTON_TEXT = "Search";
    private static final String SEARCH_FIELD_LABEL_TEXT = "Search recipes:";
    private static final String SEARCH_INTERRUPTED_TEXT = "Search interrupted. Please try again.";
    private static final String SEARCH_FAILED_TEXT = "Search failed. Please try again.";
    private static final String SEARCH_PENDING_TEXT = "Searching...";
    private static final String BACK_BUTTON_TEXT = "Back to results";
    private static final String OPEN_INTERRUPTED_TEXT = "Loading interrupted. Please try again.";
    private static final String OPEN_FAILED_TEXT = "The recipe could not be opened. Please try again.";
    private static final String RESULTS_CARD = "results";
    private static final String DETAILS_CARD = "details";
    private static final int THUMBNAIL_WIDTH = 96;
    private static final int THUMBNAIL_HEIGHT = 72;
    private static final int KEYWORD_FIELD_COLUMNS = 20;
    private static final int LAYOUT_GAP = 8;
    private static final int PAGE_PADDING = 12;
    private static final int ROW_PADDING = 4;

    private final SearchRecipesViewModel viewModel;
    private final RecipeDetailView detailView;
    private final CardLayout cards = new CardLayout();
    private final JTextField keyword = new JTextField(KEYWORD_FIELD_COLUMNS);
    private final JComboBox<RecipeSearchType> searchType = new JComboBox<>(RecipeSearchType.values());
    private final JButton search = new JButton(SEARCH_BUTTON_TEXT);
    private final JLabel message = new JLabel(" ");
    private final JPanel results = new JPanel();
    private final List<JButton> openButtons = new ArrayList<>();
    private SearchRecipesController searchRecipesController;
    private ViewRecipeController viewRecipeController;
    private boolean opening;

    /**
     * Creates the Recipes page and starts listening to its view model.
     * The controllers are supplied afterwards with
     * {@link #setSearchRecipesController(SearchRecipesController)} and
     * {@link #setViewRecipeController(ViewRecipeController)}.
     *
     * @param viewModel the model supplying results and messages
     * @param detailView the details display shown when a result is opened
     * @throws NullPointerException if viewModel or detailView is null
     */
    public RecipeSearchView(SearchRecipesViewModel viewModel, RecipeDetailView detailView) {
        this.viewModel = Objects.requireNonNull(viewModel);
        this.detailView = Objects.requireNonNull(detailView);
        this.viewModel.addListener(this);

        setLayout(cards);
        setBorder(BorderFactory.createEmptyBorder(PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));

        final JPanel searchPage = new JPanel(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        final JPanel controls = new JPanel();
        controls.add(new JLabel(SEARCH_FIELD_LABEL_TEXT));
        controls.add(keyword);
        controls.add(searchType);
        controls.add(search);
        searchPage.add(controls, BorderLayout.NORTH);
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        searchPage.add(new JScrollPane(results), BorderLayout.CENTER);
        searchPage.add(message, BorderLayout.SOUTH);
        add(searchPage, RESULTS_CARD);

        final JPanel detailsPage = new JPanel(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
        final JButton back = new JButton(BACK_BUTTON_TEXT);
        back.addActionListener(event -> cards.show(this, RESULTS_CARD));
        final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        navigation.add(back);
        detailsPage.add(navigation, BorderLayout.NORTH);
        detailsPage.add(detailView, BorderLayout.CENTER);
        add(detailsPage, DETAILS_CARD);

        search.addActionListener(event -> startSearch());
        keyword.addActionListener(event -> {
            if (search.isEnabled()) {
                startSearch();
            }
        });
        refresh();
    }

    /**
     * Sets the controller that runs the search use case.
     *
     * @param controller the search controller
     */
    public void setSearchRecipesController(SearchRecipesController controller) {
        this.searchRecipesController = controller;
    }

    /**
     * Sets the controller that opens a recipe's details.
     *
     * @param controller the view recipe controller
     */
    public void setViewRecipeController(ViewRecipeController controller) {
        this.viewRecipeController = controller;
        setOpenButtonsEnabled(!opening);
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

    private void startSearch() {
        final SearchRecipesController controller = searchRecipesController;
        if (controller == null) {
            return;
        }
        final String text = keyword.getText();
        final RecipeSearchType type = (RecipeSearchType) searchType.getSelectedItem();
        search.setEnabled(false);
        message.setText(SEARCH_PENDING_TEXT);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(text, type);
                return null;
            }

            @Override
            protected void done() {
                search.setEnabled(true);
                try {
                    get();
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    message.setText(SEARCH_INTERRUPTED_TEXT);
                }
                catch (ExecutionException exception) {
                    message.setText(SEARCH_FAILED_TEXT);
                }
            }
        }.execute();
    }

    private void openRecipe(String recipeId) {
        final ViewRecipeController controller = viewRecipeController;
        if (controller == null || opening) {
            return;
        }
        opening = true;
        setOpenButtonsEnabled(false);
        detailView.showLoading();
        cards.show(this, DETAILS_CARD);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(recipeId);
                return null;
            }

            @Override
            protected void done() {
                opening = false;
                setOpenButtonsEnabled(true);
                try {
                    get();
                    final String error = detailView.getLoadError();
                    if (!error.isEmpty()) {
                        message.setText(error);
                        cards.show(RecipeSearchView.this, RESULTS_CARD);
                    }
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    message.setText(OPEN_INTERRUPTED_TEXT);
                    cards.show(RecipeSearchView.this, RESULTS_CARD);
                }
                catch (ExecutionException exception) {
                    message.setText(OPEN_FAILED_TEXT);
                    cards.show(RecipeSearchView.this, RESULTS_CARD);
                }
            }
        }.execute();
    }

    private void setOpenButtonsEnabled(boolean enabled) {
        for (JButton button : openButtons) {
            final boolean rowEnabled = enabled && viewRecipeController != null;
            button.setEnabled(rowEnabled);
            for (Component child : button.getComponents()) {
                child.setEnabled(rowEnabled);
            }
        }
    }

    private void refresh() {
        final SearchRecipesState state = viewModel.getState();
        results.removeAll();
        openButtons.clear();
        message.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
        for (RecipeSearchResultViewData result : state.getResults()) {
            final JButton row = new JButton();
            row.setLayout(new BorderLayout(LAYOUT_GAP, LAYOUT_GAP));
            row.setMargin(new Insets(ROW_PADDING, ROW_PADDING, ROW_PADDING, ROW_PADDING));
            final RecipeImageView image = new RecipeImageView(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
            image.setOpaque(false);
            row.add(image, BorderLayout.WEST);
            row.add(new JLabel(result.getName()), BorderLayout.CENTER);
            row.getAccessibleContext().setAccessibleName(result.getName());
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            row.addActionListener(event -> openRecipe(result.getId()));
            openButtons.add(row);
            results.add(row);
            image.setImage(toUri(result.getThumbnailUrl()));
        }
        setOpenButtonsEnabled(!opening);
        results.revalidate();
        results.repaint();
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

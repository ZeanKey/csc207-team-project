package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.recipe_detail.RecipeDetailState;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipe_detail.RecipeIngredientViewData;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeDetailViewTest {

    @Test
    void backReturnsToThePageNamedInTheState() throws InterruptedException, InvocationTargetException {
        final RecipeDetailViewModel viewModel = new RecipeDetailViewModel();
        final ViewManagerModel viewManagerModel = new ViewManagerModel();
        final RecipeDetailView[] view = new RecipeDetailView[1];
        SwingUtilities.invokeAndWait(() -> view[0] = new RecipeDetailView(viewModel, viewManagerModel));
        final JButton back = findButton(view[0], "Back");
        assertFalse(back.isEnabled());

        final RecipeDetailState state = new RecipeDetailState();
        state.setName("Soup");
        state.setReturnViewName("recipes");
        viewModel.setState(state);
        SwingUtilities.invokeAndWait(() -> {
            viewModel.notifyStateChanged();
            back.doClick();
        });

        assertTrue(back.isEnabled());
        assertEquals("recipes", viewManagerModel.getState());
    }

    @Test
    void panelShowsNameAndIngredientsAndClearsWithoutRecipe()
            throws InterruptedException, InvocationTargetException {
        final RecipeDetailPanel[] panel = new RecipeDetailPanel[1];
        final RecipeDetailState state = new RecipeDetailState();
        state.setName("Soup");
        state.setIngredients(List.of(new RecipeIngredientViewData("Onion", "2"),
                new RecipeIngredientViewData("Salt", "")));
        SwingUtilities.invokeAndWait(() -> {
            panel[0] = new RecipeDetailPanel(100, 75);
            panel[0].display(state);
        });

        assertEquals("Soup", panel[0].getShownName());
        assertEquals("2 Onion\nSalt", panel[0].getShownIngredients());

        SwingUtilities.invokeAndWait(() -> panel[0].display(new RecipeDetailState()));
        assertEquals("", panel[0].getShownName());
        assertEquals("", panel[0].getShownIngredients());
    }

    private static JButton findButton(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                final JButton found = findButton((Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}

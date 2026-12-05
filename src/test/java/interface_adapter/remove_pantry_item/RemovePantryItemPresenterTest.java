package interface_adapter.remove_pantry_item;

import java.util.List;

import entity.StockLevel;
import interface_adapter.pantry.PantryItemViewData;
import interface_adapter.pantry.PantryViewModel;
import org.junit.jupiter.api.Test;
import use_case.remove_pantry_item.RemovePantryItemOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RemovePantryItemPresenterTest {
    @Test
    void removesTheRowByItsKeyEvenWhenDisplayNamesMatch() {
        final PantryItemViewData remaining = new PantryItemViewData(
                "Tomatoes", "tomato", null, StockLevel.ENOUGH, false, false);
        final PantryItemViewData selected = new PantryItemViewData(
                "Tomatoes", "chopped tomatoes", null, StockLevel.LOW, false, false);
        final PantryViewModel model = new PantryViewModel();
        model.updateItems(List.of(remaining, selected));

        new RemovePantryItemPresenter(model).prepareSuccessView(
                new RemovePantryItemOutputData(selected.displayName(), selected.ingredientKey(), "", false));

        assertEquals(List.of(remaining), model.getItems());
    }
}

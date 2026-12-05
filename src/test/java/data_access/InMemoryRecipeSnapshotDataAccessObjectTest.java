package data_access;

import entity.Recipe;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRecipeSnapshotDataAccessObjectTest {
    private final InMemoryRecipeSnapshotDataAccessObject store = new InMemoryRecipeSnapshotDataAccessObject();
    private final Recipe soup = new Recipe("meal:1", "Soup", null, null, null, null, List.of());

    @Test
    void savedRecipeIsReturnedByItsHandle() {
        final String handle = store.save(soup);

        assertSame(soup, store.findSnapshot(handle).orElseThrow());
    }

    @Test
    void savingTheSameRecipeTwiceGivesSeparateHandles() {
        final String first = store.save(soup);
        final String second = store.save(soup);

        assertNotEquals(first, second);
        assertNotEquals(soup.getId(), first);
    }

    @Test
    void unknownHandleIsEmpty() {
        assertTrue(store.findSnapshot("missing").isEmpty());
    }

    @Test
    void nullIsRejected() {
        assertThrows(NullPointerException.class, () -> store.save(null));
        assertThrows(NullPointerException.class, () -> store.findSnapshot(null));
    }
}

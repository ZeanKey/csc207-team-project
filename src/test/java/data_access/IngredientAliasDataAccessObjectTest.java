package data_access;

import entity.IngredientName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IngredientAliasDataAccessObjectTest {

    @Test
    void bundledFileLoadsAndIsAUsableTable() throws IOException {
        Map<String, String> aliases = new IngredientAliasDataAccessObject().loadAliases();

        assertEquals("Tomato", aliases.get("Tomatoes"));
        Map<String, String> table = IngredientName.toAliasTable(aliases);
        assertEquals(aliases.size(), table.size());
        assertEquals("canned tomatoes", table.get("tinned tomatos"));
    }

    @Test
    void parsesLinesIgnoringCommentsAndBlankLines() throws IOException {
        Map<String, String> aliases = IngredientAliasDataAccessObject.parse(List.of(
                "# comment", "", "  Tinned_Tomatos  =  Canned Tomatoes ", "Eggs=Egg"));

        assertEquals(Map.of("Tinned_Tomatos", "Canned Tomatoes", "Eggs", "Egg"), aliases);
        assertEquals(List.of("Tinned_Tomatos", "Eggs"), List.copyOf(aliases.keySet()));
    }

    @Test
    void malformedLinesAreReported() {
        for (String line : new String[] {"Eggs Egg", " = Egg", "Eggs = "}) {
            IOException exception = assertThrows(IOException.class,
                    () -> IngredientAliasDataAccessObject.parse(List.of("# header", line)));
            assertEquals("Ingredient alias line 2: expected \"alias = canonical name\"", exception.getMessage());
        }
        assertThrows(IOException.class,
                () -> IngredientAliasDataAccessObject.parse(List.of("Eggs = Egg", "Eggs = Egg Yolk")));
    }

    @Test
    void missingFileIsReported() {
        assertThrows(IOException.class,
                () -> new IngredientAliasDataAccessObject("/missing_aliases.txt").loadAliases());
    }
}

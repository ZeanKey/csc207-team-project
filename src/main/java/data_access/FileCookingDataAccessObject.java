package data_access;

import entity.CookingRecord;
import entity.IngredientName;
import entity.MealPlan;
import entity.Pantry;
import entity.PantryItem;
import entity.PlannedMeal;
import entity.RecipeIngredient;
import entity.StockLevel;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.complete_meal.CompleteMealDataAccessInterface;
import use_case.load_cooking_history.LoadCookingHistoryInputBoundary;
import use_case.load_uncooked_meals.LoadUncookedMealsInputBoundary;
import use_case.prepare_checklist.PrepareChecklistInputBoundary;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Stores the standalone Cooking demo's plan, fridge, and history together. */
public final class FileCookingDataAccessObject implements CompleteMealDataAccessInterface,
        LoadUncookedMealsInputBoundary.DataAccess, PrepareChecklistInputBoundary.DataAccess,
        LoadCookingHistoryInputBoundary.DataAccess {
    private final Path file;
    private MealPlan mealPlan;
    private Pantry pantry;
    private List<CookingRecord> history = List.of();

    /**
     * Loads a demo save or starts with the supplied sample data.
     *
     * @param file the standalone Cooking save file
     * @param samplePlan the sample meal plan for the current week
     * @param samplePantry the sample fridge for a new save
     */
    public FileCookingDataAccessObject(Path file, MealPlan samplePlan, Pantry samplePantry) {
        this.file = file.toAbsolutePath();
        mealPlan = samplePlan;
        pantry = samplePantry;
        if (!Files.notExists(this.file)) {
            loadFile(samplePlan.getWeekStart());
        }
    }

    @Override
    public synchronized MealPlan loadMealPlan(LocalDate weekStart) {
        return mealPlan.getWeekStart().equals(weekStart) ? mealPlan : null;
    }

    @Override
    public synchronized Pantry loadPantry() {
        return pantry;
    }

    @Override
    public synchronized List<CookingRecord> loadHistory() {
        return history;
    }

    @Override
    public synchronized Snapshot loadSnapshot(LocalDate weekStart) {
        return new Snapshot(loadMealPlan(weekStart), pantry);
    }

    @Override
    public synchronized boolean saveCompletion(Snapshot original, MealPlan updatedPlan,
                                               Pantry updatedPantry, CookingRecord record) {
        if (original.mealPlan() != mealPlan || original.pantry() != pantry) {
            return false;
        }
        if (history.stream().anyMatch(entry -> entry.weekStart().equals(record.weekStart())
                && entry.slot().equals(record.slot()))) {
            throw new SlotAlreadyRecordedException();
        }

        final List<CookingRecord> records = new ArrayList<>(history);
        records.add(record);
        final JSONObject data = new JSONObject()
                .put("plan", writePlan(updatedPlan))
                .put("pantry", writePantry(updatedPantry))
                .put("history", FileCookingLogDataAccessObject.writeRecords(records));
        writeFile(data);
        mealPlan = updatedPlan;
        pantry = updatedPantry;
        history = List.copyOf(records);
        return true;
    }

    private void loadFile(LocalDate currentWeek) {
        try {
            final JSONObject data = new JSONObject(Files.readString(file));
            final JSONObject plan = data.getJSONObject("plan");
            if (LocalDate.parse(plan.getString("week")).equals(currentWeek)) {
                mealPlan = readPlan(plan, currentWeek);
            }
            pantry = readPantry(data.getJSONArray("pantry"));
            history = FileCookingLogDataAccessObject.readRecords(data.getJSONArray("history"));
        }
        catch (IOException | JSONException | DateTimeParseException
                | IllegalArgumentException exception) {
            throw new IllegalStateException("Could not load Cooking demo data.", exception);
        }
    }

    private void writeFile(JSONObject data) {
        try {
            FileCookingLogDataAccessObject.replaceFile(file, data.toString(2));
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not save Cooking demo data.", exception);
        }
    }

    private MealPlan readPlan(JSONObject data, LocalDate week) {
        final MealPlan plan = new MealPlan(week);
        final JSONArray meals = data.getJSONArray("meals");
        for (int index = 0; index < meals.length(); index++) {
            final JSONObject entry = meals.getJSONObject(index);
            final List<RecipeIngredient> ingredients = new ArrayList<>();
            final JSONArray items = entry.getJSONArray("ingredients");
            for (int item = 0; item < items.length(); item++) {
                final JSONObject ingredient = items.getJSONObject(item);
                final String measure = ingredient.has("measure")
                        ? ingredient.optString("measure", null) : "";
                ingredients.add(new RecipeIngredient(
                        IngredientName.fromRawName(ingredient.getString("name")), measure));
            }
            final String thumbnail = entry.optString("thumbnail", null);
            final PlannedMeal meal = PlannedMeal.restore(
                    entry.getString("recipeId"), entry.getString("recipeName"),
                    entry.optString("category", null), entry.optString("area", null),
                    entry.optString("instructions", null),
                    thumbnail == null ? null : URI.create(thumbnail),
                    ingredients, entry.getBoolean("cooked"));
            plan.assign(FileCookingLogDataAccessObject.readSlot(entry), meal);
        }
        return plan;
    }

    private JSONObject writePlan(MealPlan plan) {
        final JSONArray meals = new JSONArray();
        plan.getMeals().forEach((slot, meal) -> {
            final JSONArray ingredients = new JSONArray();
            for (RecipeIngredient ingredient : meal.getIngredients()) {
                final String measure = ingredient.getMeasureDescription();
                ingredients.put(new JSONObject()
                        .put("name", ingredient.getName().getDisplayName())
                        .put("measure", measure == null ? JSONObject.NULL : measure));
            }
            meals.put(FileCookingLogDataAccessObject.writeSlot(slot)
                    .put("recipeId", meal.getRecipeId())
                    .put("recipeName", meal.getRecipeName())
                    .put("category", meal.getCategory())
                    .put("area", meal.getArea())
                    .put("instructions", meal.getInstructions())
                    .put("thumbnail", Objects.toString(meal.getThumbnail(), null))
                    .put("cooked", meal.isCooked())
                    .put("ingredients", ingredients));
        });
        return new JSONObject().put("week", plan.getWeekStart().toString()).put("meals", meals);
    }

    private Pantry readPantry(JSONArray items) {
        final Pantry result = new Pantry();
        for (int index = 0; index < items.length(); index++) {
            final JSONObject item = items.getJSONObject(index);
            final LocalDate expiry = item.isNull("expiryDate")
                    ? null : LocalDate.parse(item.getString("expiryDate"));
            result.add(new PantryItem(IngredientName.fromRawName(item.getString("name")),
                    expiry, StockLevel.valueOf(item.getString("stockLevel"))));
        }
        return result;
    }

    private JSONArray writePantry(Pantry updatedPantry) {
        final JSONArray items = new JSONArray();
        for (PantryItem item : updatedPantry.sortedByExpiry()) {
            final LocalDate expiry = item.getExpiryDate();
            items.put(new JSONObject()
                    .put("name", item.getName().getDisplayName())
                    .put("expiryDate", expiry == null ? JSONObject.NULL : expiry.toString())
                    .put("stockLevel", item.getStockLevel().name()));
        }
        return items;
    }

}

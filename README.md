# MealMate

A Java Swing desktop app that plans a week of meals from what is in your fridge: find recipes, plan the week, shop for what is missing, and log what you cooked.

**Current status:** all five use cases are merged and reachable from one window (`app.Main`) through the nav bar: Recipes, Fridge, Meal Plan, Shopping List and Cook. Recipes come from TheMealDB; the fridge, meal plans, shopping list and cooking history are saved as JSON files. 269 tests pass, with 100% line coverage of the Entity and Use Case layers (see [Testing and Code Quality](#testing-and-code-quality)).

## Contents

- [Team Information](#team-information)
- [Project Domain](#project-domain)
- [User Stories](#user-stories)
- [Use Cases](#use-cases)
- [Minimal Viable Product (MVP)](#minimal-viable-product-mvp)
- [Interactors](#interactors)
- [Entities](#entities)
- [API Usage](#api-usage)
- [View Architecture](#view-architecture)
- [Data Access](#data-access)
- [Design Diagrams](#design-diagrams)
- [How to Run](#how-to-run)
- [Testing and Code Quality](#testing-and-code-quality)
- [Notes](#notes)

---

## Team Information

### Team Name

TODO

### Team Members

- Zean Du
- Shaoheng Fan
- Yilin Hou 
- Shengxi Zeng
- Shuyin Hu

---

## Project Domain

Food & Home / Productivity / Recipe Organizer 

MealMate is a desktop app that helps people decide what to cook this week and what to buy. The user keeps track of what is in the fridge, finds recipes from an online recipe database, puts them into a weekly meal plan, and gets a shopping list of only what is missing. After cooking a planned meal, the user marks it done, updates what is left in the fridge, and builds up a cooking history.

---

## User Stories

### User Story 1: Browse Recipes
As a user, I want to search for recipes by name or by ingredient and read a recipe's details, so that I can find something to cook and add it to my week.

### User Story 2: Manage Fridge
As a user, I want to record the ingredients I have at home, when they expire, and whether I'm running low, so that I know what I can cook with and what to use first.

### User Story 3: Plan the Week
As a user, I want to see my week as a grid of days and meals and remove or rearrange what I've planned, so that I have a clear plan for what to eat.

### User Story 4: Shopping List
As a user, I want a shopping list generated from my meal plan and my fridge, so that I only buy what I'm missing or running low on.

### User Story 5: Log Cooking
As a user, I want to mark a planned meal as cooked, record which ingredients I used up, and look back at what I've cooked, so that my fridge stays accurate and I can see my cooking habits.

---

## Use Cases

Each use case below is led by one member. A lead owns every View listed under their use case. Each lettered step (1a, 1b, …) is implemented as its own small use case with its own Interactor, boundaries and data access interface; see [Interactors](#interactors) for the full list.

### Use Case 1: Browse Recipes

**Views owned:** `RecipeSearchView`, `RecipeDetailView` (includes the "Add to meal plan" day/meal picker)

**1a. Search recipes**
- Main flow:
  1. The user opens the Recipes page, types a keyword, and chooses "by name" or "by ingredient".
  2. The system shows a list of matching recipes (name and picture).
- Alternative flows:
  - The keyword is empty: the system asks the user to enter a keyword.
  - Nothing matches: the system says no recipes were found.
  - The recipe service can't be reached: the system shows an error and suggests trying again.

**1b. View recipe details**
- Main flow:
  1. The user selects a recipe from the search results.
  2. The system shows its name, category, cuisine, picture, ingredients with amounts, and instructions.
  3. The user presses "Back" and returns to the search results.
- Alternative flows:
  - The recipe can't be loaded: the system shows an error and stays on the search results.

**1c. Add recipe to meal plan**
- Main flow:
  1. On the details page, the user chooses a day of the current week and a meal (breakfast, lunch or dinner) and presses "Add to plan".
  2. The system saves the recipe into that slot and confirms.
- Alternative flows:
  - The slot already has a meal: the system says so and asks the user to pick another slot (or remove the existing meal from the Meal Plan page first).

### Use Case 2: Manage Fridge

**Views owned:** `PantryView`, `AddPantryItemDialog`

**2a. View fridge**
- Main flow:
  1. The user opens the Fridge page.
  2. The system lists every item with its expiry date and stock level, soonest expiry first. Items expiring within 3 days are highlighted; expired items are marked.

**2b. Add an item**
- Main flow:
  1. The user presses "Add", starts typing an ingredient name, and picks one from the suggestions.
  2. The user optionally sets an expiry date and presses "Save".
  3. The new item appears in the list with stock level "enough".
- Alternative flows:
  - The name isn't one of the known ingredients: the system doesn't accept it and asks the user to pick from the suggestions.
  - The ingredient is already in the fridge: the system says so.
  - The expiry date is in the past: the system says the date is invalid.

**2c. Update or remove an item**
- Main flow:
  1. The user selects an item and marks it "running low", "enough", or removes it.
  2. The list updates.

### Use Case 3: Plan the Week

**Views owned:** `MealPlanView` (with a side panel for the selected meal)

**3a. View the week**
- Main flow:
  1. The user opens the Meal Plan page.
  2. The system shows a 7 × 3 grid (Monday–Sunday × breakfast/lunch/dinner) for the current week. Each filled slot shows the recipe name and whether it has been cooked.
  3. The user selects a filled slot, and the side panel shows the recipe name and its ingredients with amounts.
- Alternative flows:
  - Nothing is planned yet: the grid is empty and the system suggests going to the Recipes page.

**3b. Remove or move a meal**
- Main flow:
  1. The user selects a filled slot and presses "Remove", or "Move" and picks an empty slot.
  2. The grid updates.
- Alternative flows:
  - The target slot is already filled: the system says so.
  - The meal is already cooked: it can't be moved.

### Use Case 4: Shopping List

**Views owned:** `ShoppingListView`

**4a. Generate the list**
- Main flow:
  1. The user opens the Shopping List page. The system shows the last list generated, if any. The user presses "Generate".
  2. The system looks at every meal in this week's plan that hasn't been cooked yet and collects their ingredients.
  3. The system lists what the user needs to buy in two groups:
     - **Missing:** not in the fridge, or in the fridge but expired.
     - **Running low:** in the fridge but marked "running low".
     Each ingredient appears once, with the meals that need it.
- Alternative flows:
  - The plan has no uncooked meals: the system says there is nothing to shop for.
  - Everything is already in the fridge: the system says there is nothing to buy.

**4b. Tick off items**
- Main flow:
  1. While shopping, the user ticks items as bought.
  2. The ticks are saved, so they are still there after restarting the app.
- Alternative flows:
  - The user regenerates the list: items that are still needed keep their ticks; items no longer needed disappear.

### Use Case 5: Log Cooking
**Views owned:** `CookView`, `CookingHistoryView`, `CookingStatsView` (extension)

**5a. Complete a planned meal**
- Main flow:
  1. The user opens the Cook page. The system lists this week's planned meals that haven't been cooked yet, by day.
  2. The user selects one and presses "I cooked this".
  3. The system shows the meal's ingredients. For each ingredient that is in the fridge, the user chooses "used up", "running low", or "still enough". Ingredients not in the fridge are shown as "not in fridge" and can't be changed.
  4. The user presses "Confirm".
  5. The system updates the fridge (removes "used up" items, marks "running low" items), marks the meal as cooked in the plan, adds an entry to the cooking history, and refreshes the list (the meal is no longer in it).
- Alternative flows:
  - There are no uncooked meals this week: the system says so and suggests the Meal Plan page.
  - The meal was already marked as cooked (e.g. the list was out of date): the system says so and refreshes the list.
  - If cooking was already recorded for that week and slot, the user can move the replacement meal to another slot.
  - The user presses "Cancel": nothing changes.

**5b. View cooking history**
- Main flow:
  1. On the Cook page, the user presses "History".
  2. The system lists everything cooked, newest first, with the date and meal.
- Alternative flows:
  - Nothing has been cooked yet: the system says so.

**5c. View cooking statistics (extension)**
- Main flow:
  1. On the History page, the user presses "Stats".
  2. The system shows the most-cooked recipes, the number of meals cooked per week, and the share of planned meals that were actually cooked.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case | Extensions (after MVP) |
|---|---|---|
| Zean | 1a Search, 1b Details, 1c Add to plan | Random recipe; "cook with what's in my fridge" search |
| Yilin Hou | 2a View, 2b Add, 2c Update/remove fridge items; ingredient name catalog | Filter by expiring soon |
| Shuyin Hu | 3a View week and a planned meal, 3b Remove/move | Switch to previous/next week; copy last week |
| Shaoheng Fan | 4a Generate, 4b Tick off | Bought items go straight into the fridge; export as text |
| Jesse Zeng | 5a Cook a planned meal, 5b History | 5c Stats; undo a completion |

Use cases 1 and 2 don't depend on any other use case, so they are the first end-to-end prototype for Milestone 2.

---

## Interactors

Each lead splits their use case into small Interactors, one per user action. Each Interactor has its own input boundary, output boundary, input/output data, data access interface, Controller and Presenter, in its own package (`use_case.<name>`, `interface_adapter.<name>`).

| Lead | Interactors (MVP) | Data access interfaces it needs, implemented by |
|---|---|---|
| 1 Recipes | `SearchRecipes`, `ViewRecipeDetail`, `AddToMealPlan` | recipes → `MealDbRecipeDataAccessObject`; meal plan → `FileMealPlanDataAccessObject` |
| 2 Fridge | `LoadPantry`, `AddPantryItem`, `UpdateStockLevel`, `RemovePantryItem`, `LoadIngredientCatalog` | fridge → `FilePantryDataAccessObject`; catalog → `MealDbIngredientCatalogDataAccessObject` |
| 3 Meal Plan | `LoadMealPlan`, `RemovePlannedMeal`, `MovePlannedMeal` | meal plan → `FileMealPlanDataAccessObject` |
| 4 Shopping | `LoadShoppingList`, `GenerateShoppingList`, `ToggleBought` | shopping list → `FileShoppingListDataAccessObject`; meal plan, fridge (read only) |
| 5 Cooking | `LoadUncookedMeals`, `PrepareChecklist`, `CompleteMeal`, `LoadCookingHistory` | `SharedCookingDataAccessObject` uses the shared meal plan and fridge DAOs plus `FileCookingLogDataAccessObject` |

---

## Entities

### IngredientName (value object)
Every ingredient in the app is compared through this class, never through a raw `String`.

+ Normalization rules (how the key is built):
1. Underscores become spaces (the filter endpoint uses `chicken_breast`), runs of whitespace collapse to one space, the ends are trimmed, and the result is lower-cased.
2. A known alias is replaced by its canonical spelling, e.g. `tomatoes` → `tomato`, `scallions` → `spring onions`, `minced beef` → `ground beef`. Only spellings of the same ingredient are aliases; related ingredients such as "Chopped Tomatoes" and "Tomato" stay different.
+ Fields:
- `displayName: String` the trimmed name as the user or the API wrote it; never changed by normalization
- `key: String` the normalized name, used for comparison
+ Methods:
- `equals(Object): boolean` two names are equal when their keys are equal, so "Chicken Breasts" equals "chicken_breast"
- `hashCode(): int` hash of the key, consistent with `equals`, so names work as map keys (e.g. in `Pantry`)
- `getDisplayName(): String` returns the display name
- `getKey(): String` returns the normalized key
- `toString(): String` returns the display name
+ Static Methods:
- `fromRawName(String): IngredientName` creates a name from user or API text; throws `IllegalArgumentException` if the text is `null` or blank

### RecipeIngredient
+ Fields: 
- `name: IngredientName`
- `measure: String` free text from the recipe, e.g. "1/4 cup" or "sprinkling"
+ Methods:
- `getName(): IngredientName` returns the name, for comparing with fridge items
- `getDisplayName(): String` returns the name as shown to the user
- `getMeasureDescription(): String` returns the measure text unchanged
- `equals(Object)` / `hashCode()` compare both the name and the measure

### Recipe
A read-only snapshot of a recipe. The data source supplies an ID intended to remain stable across snapshots of the same recipe.

+ Fields:
- `id: String` source-qualified recipe identifier
- `name: String` recipe name
- `category: String` recipe category; may be `null`
- `area: String` cuisine or region; may be `null`
- `instruction: String` preparation instructions; may be `null`
- `thumbnail: URI` image location; may be `null`
- `ingredients: List<RecipeIngredient>` recipe ingredients; may be empty
+ Constructor:
- `Recipe(String id, String name, String category, String area, String instruction, URI thumbnail, List<RecipeIngredient> ingredients)` intended to be called by a data access object. ID, name, the ingredient list, and its elements cannot be `null`.
+ Methods:
- `getId(): String` returns the recipe ID
- `getName(): String` returns the recipe name
- `getCategory(): String` returns the category
- `getArea(): String` returns the cuisine or region
- `getInstruction(): String` returns the preparation instructions
- `getThumbnail(): URI` returns the image location
- `getIngredients(): List<RecipeIngredient>` returns a mutable, shallow copy of the ingredient list

### StockLevel (enum)
- `ENOUGH`, `LOW`. "Out of stock" is not a level: an item that is used up is removed from the fridge.

### PantryItem
- Fields: `name: IngredientName`, `expiryDate: LocalDate` (optional), `stockLevel: StockLevel`
- Methods: `isExpired(today)`, `expiresWithin(today, days)`

### Pantry
- Fields: `items: Map<IngredientName, PantryItem>`
- Methods: `add(item)` (rejects duplicates), `remove(name)`, `find(name)`, `setStockLevel(name, level)`, `sortedByExpiry()`

### MealSlot (value object) and MealType (enum)
- `MealSlot` fields: `day: DayOfWeek`, `mealType: MealType`
- `MealType`: `BREAKFAST`, `LUNCH`, `DINNER`

### PlannedMeal
- Fields: `recipeId`, `recipeName`, `category`, `area`, `instructions`, `thumbnail: URI` (the last four may be `null`), `ingredients: List<RecipeIngredient>`, `cooked: boolean`. Together these are a snapshot of the recipe taken when the meal is added.
- The snapshot means use cases 3, 4 and 5 never need the API.
- Static methods: `fromRecipe(recipe)` takes the snapshot from a `Recipe` (used by 1c); `restore(...)` rebuilds a saved meal, including its `cooked` flag, when a DAO reads it back.
- Methods: `copy()` returns an independent copy; `markCooked()` (fails if already cooked). `markCooked()` only changes the `cooked` field; it doesn't create anything.

### MealPlan
- Fields: `weekStart: LocalDate` (always a Monday), `meals: Map<MealSlot, PlannedMeal>`
- Methods: `assign(slot, meal)` (fails if the slot is taken), `remove(slot)`, `move(from, to)` (fails if the target is taken or the meal is cooked), `uncookedMeals()`

### ShoppingItem
- Fields: `name: IngredientName`, `reason: MISSING | LOW`, `neededFor: Set<String>` (recipe names), `bought: boolean`

### ShoppingList
- Fields: `weekStart: LocalDate`, `items: List<ShoppingItem>`
- Methods: `toggleBought(name)`

### CookingRecord (record)
- Fields: `recipeId`, `recipeName`, `cookedOn: LocalDate`, `weekStart: LocalDate`, `slot: MealSlot`
- A new record is appended every time a meal is cooked. A slot can be completed only once, but the same recipe can be cooked many times in different slots and weeks, so counting records gives "most cooked" without contradiction.

### Which use cases use which entities

| Entity | 1 Recipes | 2 Fridge | 3 Plan | 4 Shopping | 5 Cooking |
|---|---|---|---|---|---|
| `IngredientName` | ✓ | ✓ | | ✓ | ✓ |
| `Recipe`, `RecipeIngredient` | ✓ | | ✓ (via `PlannedMeal`) | ✓ (via `PlannedMeal`) | ✓ (via `PlannedMeal`) |
| `Pantry`, `PantryItem`, `StockLevel` | | ✓ | | reads | writes |
| `MealPlan`, `PlannedMeal`, `MealSlot` | writes (1c) | | ✓ | reads | writes `cooked` |
| `ShoppingList`, `ShoppingItem` | | | | ✓ | |
| `CookingRecord` | | | | | ✓ |

---

## API Usage

**API Name:** TheMealDB

**Documentation:** https://www.themealdb.com/api.php

**How it is used in the program:**
- Only two places call the API: the recipe data access object (use case 1) and the ingredient catalog loader (use case 2). Everything else reads local files.
- We use the free test key `1`. Filtering by several ingredients at once is a paid feature, so we don't use it.
- Recipes are not cached: searching and opening a recipe need an internet connection. A recipe added to the meal plan is saved as a snapshot (see `PlannedMeal`), so use cases 3, 4 and 5 work offline.
- If the API can't be reached, Recipes shows an error and the rest of the app keeps working.

| Endpoint | Purpose | Used by | Status |
|---|---|---|---|
| `search.php?s=<name>` | Search by recipe name; returns full recipes | 1a | In use (`MealDbRecipeDataAccessObject`) |
| `filter.php?i=<ingredient>` | Search by one ingredient; returns partial recipe data | 1a | In use (`MealDbRecipeDataAccessObject`) |
| `lookup.php?i=<id>` | Full recipe by id | 1b | In use (`MealDbRecipeDataAccessObject`) |
| `list.php?i=list` | All known ingredient names | 2b (catalog) | In use; cached in `cache/ingredients.json` (`MealDbIngredientCatalogDataAccessObject`) |
| `random.php` | One random recipe | 1 (extension) | Not implemented |

**What the responses look like** (abridged from real responses):

A full recipe (`search.php`, `lookup.php`):
```json
{
  "meals": [
    {
      "idMeal": "52771",
      "strMeal": "Spicy Arrabiata Penne",
      "strCategory": "Vegetarian",
      "strArea": "Italian",
      "strInstructions": "Bring a large pot of water to a boil...",
      "strMealThumb": "https://www.themealdb.com/images/media/meals/....jpg",
      "strIngredient1": "penne rigate",   "strMeasure1": "1 pound",
      "strIngredient2": "olive oil",      "strMeasure2": "1/4 cup",
      "strIngredient3": "garlic",         "strMeasure3": "3 cloves",
      "strIngredient8": "Parmigiano-Reggiano", "strMeasure8": "sprinkling",
      "strIngredient9": "",               "strMeasure9": "",
      "strIngredient16": null,            "strMeasure16": null
    }
  ]
}
```

A filter result (`filter.php`), which has to be followed by `lookup.php` to get ingredients:
```json
{ "meals": [ { "strMeal": "Chick-Fil-A Sandwich", "strMealThumb": "https://...jpg", "idMeal": "53016" } ] }
```

The ingredient list (`list.php?i=list`), several hundred entries and about 600 KB, so we download it once and cache it:
```json
{ "meals": [ { "idIngredient": "1", "strIngredient": "Chicken", "strDescription": "...", "strThumb": "https://...png", "strType": null } ] }
```

**What this means for our design:**
- Ingredients come as 20 numbered pairs (`strIngredient1`…`strIngredient20`, `strMeasure1`…`strMeasure20`). Unused pairs are `""` or `null`, so the parser has to skip both.
- **Amounts can't be calculated with.** Measures are free text with different units for every ingredient ("1 pound", "1 tin", "6 leaves", "sprinkling"), and the fridge doesn't know how many grams of anything it holds. That is why the fridge uses a stock level (enough / running low) instead of quantities, and why the user tells the app what was used up after cooking.
- **Names aren't spelled consistently.** The catalog says `"Chicken"`, recipes use lowercase like `"garlic"`, and the filter endpoint expects `chicken_breast`. `IngredientName` normalizes all of these.
- When nothing matches, `search.php` and `filter.php` return `{"meals": null}`. The parser treats `null` like an empty list, so the user sees "no recipes found" rather than an error.

---

## View Architecture

We follow ca-login: a `CardLayout` panel controlled by `ViewManager`, whose state (the name of the visible View) lives in `ViewManagerModel`. On top of that, the main window has a fixed navigation bar with five buttons, one per member: Recipes, Fridge, Meal Plan, Shopping List, Cook.

| View | Owner | Opened from |
|---|---|---|
| `RecipeSearchView` | 1 | Nav bar |
| `RecipeDetailView` | 1 | `RecipeSearchView` |
| `PantryView` (+ `AddPantryItemDialog`) | 2 | Nav bar |
| `MealPlanView` | 3 | Nav bar |
| `ShoppingListView` | 4 | Nav bar |
| `CookView` | 5 | Nav bar |
| `CookingHistoryView` (+ `CookingStatsView`) | 5 | `CookView` |

**Rules for how Views work together:**

1. **A Presenter only writes to its own use case's ViewModel.** No member's Presenter ever changes another member's ViewModel. Presenters may switch the visible View through `ViewManagerModel`, as in ca-login's `LoginPresenter`.
2. **Nobody calls another member's Controller.** A View only holds the Controllers of its own lead's use cases. When a use case needs data that another use case produces, it gets it through its own data access interface, and the DAO that owns that file implements that interface too (see [Data Access](#data-access)). For example, 1c (add to plan) declares `AddToMealPlanDataAccessInterface`, and `FileMealPlanDataAccessObject`, which also serves 3, implements it. Members' pages are connected only through the nav bar.
3. **Views reload whenever they are shown.** Each owner provides a small "load" use case (2a, 3a, loading the saved list in 4, 5b). We add one thing to ca-login's `ViewManager`: a page that shows saved data registers an action when it is added (`addView(name, page, page::onShown)`), and `ViewManager` runs it each time that page becomes visible, no matter who switched to it (the nav bar, a Back button, or a Presenter). The Fridge, Meal Plan, Shopping List and Cook pages use this to call their own load controller. So when 1c adds a meal or 5a changes the fridge, the Meal Plan and Fridge pages show the new data the next time they appear, with no messages between members' code. The Recipes pages register an empty action, because they only show what the user just searched for or opened.
4. **Moving between pages happens only inside one member's own Views** (search ↔ details, Cook ↔ History), through their own Presenters.

So each member's code depends only on the shared entities, the shared `ViewManagerModel`, and the data access interfaces their own use cases declare.

---

## Data Access

Following ca-login, each use case declares the small data access interface it needs, and one class per stored file implements all the interfaces that touch that file. For example, `FileMealPlanDataAccessObject` implements the interfaces of 1c, 3a, 3b, 4a, 5a and 5c. Every interface also gets an in-memory implementation for unit tests and for working before the file version is ready.

| Stored data | File | Read by | Written by |
|---|---|---|---|
| Ingredient catalog | `cache/ingredients.json` | 2b | 2 (first run) |
| Fridge | `data/pantry.json` | 2, 4, 5a | 2, 5a |
| Meal plans (by week) | `data/mealplans.json` | 1c, 3, 4, 5a, 5c | 1c, 3, 5a |
| Shopping list | `data/shopping_list.json` | 4 | 4 |
| Cooking history | `data/cooking_log.json` | 5 | 5a |

`AppBuilder` gives `CookingScreens` the same plan and fridge DAOs used by the other screens and a `FileCookingLogDataAccessObject`. Opening Cook reloads the pending meals. Confirm saves the plan, then the fridge, then appends history. If a save fails, Cooking restores the attempted plan and fridge writes and reports whether recovery succeeded. The history file is replaced atomically. Recovery runs while the app is open and cannot undo a process exit mid-save.

JSON is read and written with `org.json`, and HTTP calls use OkHttp, the same libraries as ca-login.

---

## Design Diagrams

### Sequence Diagrams

Sources are in [`plantuml/`](plantuml). The images below are rendered from those sources by the PlantUML server, so if you edit a `.puml` file, re-encode its link (e.g. `java -jar plantuml.jar -encodeurl file.puml`).

#### Use Case 3: Plan the Week

**3a. View the week** ([source](plantuml/uc3a-load-meal-plan.puml))

![Use Case 3a sequence diagram](https://www.plantuml.com/plantuml/svg/VLHDRzim3BtxLn2vp0RI3biF0uocG9QqG85cBHQiknGOM8jnj2YI9z5D--z7oSv7kpMN81RV8yNtIB5cG_0Z44nGViwmX7jD6-0bmOPe1VcDGpKZD7S6RP5XoywswqVoMLXfsw37DOGbAhVHjeO5ca274VhJagreHY5WJMEZQmiLMHP-XXKx7slxJD2iAzsWPHXymoTT8sjdlw8V00QG4pW_ZnUxk7YDZMSpj9AxGzxFtW5kMuYn3XdR_3_siEM9i-oTCNt-2NiZhFtfCUvrx3DrcRZoATIjriU8KsGSLvM8bb8iiA87crzfG_yYRXz_KyL5gZ0Ttqg568CkUAp8dQUGd4ZK-2NStU4n_MPEaKcizAzNiViGNXOjXPEBP5i9bT7Lgai0CSCWY-SI5g-wQUiDJFpJG3ndPCe7wyXe8gDui0ljwSwxXZo_J9PeQr9vaKcAc2XMBsKCtGOQoJG4trfmTYu7Dg9YN739l1BecQfM2h1J-59awLIYqPvzyBMFJSjHrPvIP16xeyGzaIjxXf5eO0K1RY4RX9n2Mt0qfuIQU9istn4BMGR34F29LEeuG8Ns0yCZWITK6IJsoQuaBxtRo4J91DPeabwNpnKrSMa4t5TCdfRGU18hwGgrYKhato_7qrzNu-kRosaXu8GITEUbo1YpHTi8FTHUgw6iCGDvxtn6ij_fXh1mhLMGomRRrYG1QTtm2-pVYhUNtaRWOwBix_aw_5DKkMsvb_nquTqwZnLb2FBFdo0Ons4Oxw0jA44CmJgGcTMiAHJlTJzlqq8a0GwztLSweeMKhSWOARlk7ZAvIjTjUYE5CAWTi8Fl9Fj2OG1BRSLLiYhBkbm7Onfp7enmFvnfQKhu0izmrilU5nEzEl6pqGZcP6JT0M6XnNoLv81S56Z5c2g-uPP8aIfWDDejOb-vsqHClRoj6xGIOz6IAMNaOXTWSKt31rivjv92qMZ7Gv1dtfFI8dZu2m00)

**3b. Move a meal** ([source](plantuml/uc3b-move-planned-meal.puml))

![Use Case 3b move sequence diagram](https://www.plantuml.com/plantuml/svg/bLJ9Rjim4BthAmQ-r4ATzj2R40GGR0K8OiT1dGOf4C2WgR7CcY9LYehZl-yCwQr92xS7orpclLdU3Bto6k5RYp0KzFcoo61YNn04r2Wqz7bphuKnM4xe84r4vwtfwWMwf5qhqmWdQcXNehGRPIfO2jtYwGt-xD18d63RYWfphIe34eqdV2AajuwTkuIilPAg4SP3ZpsnqqU5cnw85dW1bvVyTtNrnlRt08VMU6UrHXU0G-yq0O-dP-0t75W8Ay1fI-XzTSvWHyABN4fADB0iXSHdqxzM6lVv72scYnyeVHgSZF8fEU4xY9Vl_EpWmPeNP5uOh_psJ4Jt3jjGweYa7I4FXtzpmrMUs19rG8NLhlPnGxY4DOEBgoXCHYfhIWUMYafSGgkj7u3KIgvZIBqas95zm6MmKjMAEc7b0Ul6RmEYVKiQ2Rnm5VfWSM09gcQ0hoWxZ_qDudf6TkHqwMmz4jkuu8G6pyRRSE9jRE009XBMziZnhW-QphCaQS9sPCugPK2XxCjqT9jI9siAKRnGyWrTjI25-U1XWU1Gb0a4zCN1gLyvkw7kecfLGXE7n-9LOkELDMIyynZqog1nI3BXjL2Qy-z_BVBH_3g_6HUZD46QDZ0s3gioqEEyUx5QvuZkflD9aOzt9AseCU2WeR9ZUHO-ooV5V3QUFkm8GWX2Sy9RaDR-2qS-vco-puVJwUqXdHF53toniyx7HE7C7_BRucx7PTSd69wS36fIkizbufP8ZzTHO1Rne31hoHQihbm9K-5HsA0stVsdjkUh-bWSr0NOIRDtzKVih0klHe1pJmwewMYcyOuK3HocJFYN11Z1uqXdq3KbHGSjnmZzogaIFiQ1BU7fKm_eRKRdh4kJY3YPTuOCGqNAVlfskYDl2SmueBu8BpzyZcI_0000)

**3b. Remove a meal** ([source](plantuml/uc3b-remove-planned-meal.puml))

![Use Case 3b remove sequence diagram](https://www.plantuml.com/plantuml/svg/bLJ1Rjim3BthAuXSPcFfTjZDA0eOIGeKQDgYtOeU1XIAnBXQ5CcJvARv-v5od6HRXs07svB8Hpu-KaucMOHl4M4YwVLbKS4zhlqhWeGrIWj5lxspqZdKSpegXUoITzrwWK74bN6j378DyKLglp6kWQMq4Oyj-BD3ft2ECSe6QsiQ1mfT8hoGAld0188WxsIKQQLBCE9CdFJHu6O4CW8luFoSFnSNl_l-HN7YNGhUMWmPEad14lHmUZB05PFBr780sX9-KEaaUYgJh9MYSdESfLJutHMNnk9GrS7ZTl43LIfpccbzIsdO1htnpqm3F7lpWjndBfcqFSdfBc3CalTOsX5sV_YlHApst6kq6PLNknxq6y89xXsSNVGDggZRbWg2fI6XDKJhqnYKDMera1g9x4c8t9SAy0rLbx3O8AuU4j4OWvRRSPw_hziMIv4T2S1zEFY_qxMsIonVATYJ0Ane1GsceQ13af9cpoQ8yfLejcIAeAJxa621451g0Hbzja-RNeBVq2nGNOsq52FXx4rXcuntvBpBc9Mje0r8WkAbD9QhBUvdzVJvihwwdarBWNG_iZ9W8k2wJTkJ-9lRv_ciljvX_GeAvVsAcBD8cNdFcnNHaBmlZqBoe5GxOy5vZuozGgp2NY8MWprO7lKYNOC7PR9SPFjFSKwLzr0_plRo0FG2xLEzYtteyXN9S6xgc0gaySKRkSOSmsd1ZyWmWlVJMq7NQc87aJb2qGIZuUCmcngUFes0VaWOWW-bw357mysWITP45-L-aFCL629hu9Wyllbt1v_xOBy0)

#### Use Case 5: Log Cooking

Sources: [5a Complete a meal](plantuml/uc5a-complete-meal.puml) and [5b View history](plantuml/uc5b-cooking-history.puml).

---

## How to Run

1. Install JDK 17 or newer and Maven.
2. Clone this repository and open it in IntelliJ.
3. Run `app.Main`.

The first run downloads the ingredient list from TheMealDB into `cache/ingredients.json`, so the Fridge page needs an internet connection once. Searching and opening recipes always need a connection. Your fridge, meal plans, shopping list and cooking history are saved as JSON under `data/` in the working directory; delete that folder to start fresh.

### Cook and History (5a and 5b)

#### Demo in the shared app

1. Run `app.Main` with two uncooked meals in this week's plan. For the meal you will complete, use one ingredient in the fridge and one missing ingredient that the other meal does not need.
2. In **Shopping List**, click **Generate** and check that the missing ingredient appears.
3. In **Cook**, select the meal and click **I cooked this**. Choose **Used up** for the ingredient in the fridge and click **Cancel**. The meal should still be pending and the fridge should be unchanged. Reopen the checklist and confirm the same choice. The completed meal leaves the pending list.
4. Check **Meal Plan** for the cooked marker and **Fridge** for the inventory change. Generate the shopping list again and check that the ingredient needed only by the completed meal is gone.
5. Open **History** from **Cook** to see the saved meal. Restart `app.Main` with the same data directory and check the cooked marker, fridge, and history again.

#### Standalone demo with sample meals

1. Run `app.CookingDemo` in IntelliJ. To start fresh, pass an unused file path as the first program argument.
2. Select **Tomato pasta** and click **I cooked this**. Choose **Used up** for Garlic, leave Pasta at **Running low**, and note that Tomato is marked **Not in fridge**.
3. Click **Confirm**. Tomato pasta leaves the list and **Carrot soup** stays. Open **History** to see Tomato pasta, then close and run the demo with the same file to show that the entry survives.

The standalone demo saves its sample plan, fridge, and history in `target/demo-data/cooking-demo.json` by default. Use a file outside `target/` if you want to keep the save after `mvn clean`.

---

## Testing and Code Quality

```bash
mvn test                       # unit tests; also writes the JaCoCo report to target/site/jacoco/
mvn checkstyle:checkstyle      # style report in target/checkstyle-result.xml
```

Every pull request runs both on GitHub Actions ([`ci.yml`](.github/workflows/ci.yml)). The run summary shows coverage by layer and Checkstyle findings by check, and the full reports are uploaded as artifacts.

Results on `main` at `7a04a9d` (2026-12-05):

| Layer | Line coverage | Branch coverage |
|---|---|---|
| `use_case` | 822 / 822 (100%) | 171 / 184 |
| `entity` | 294 / 294 (100%) | 140 / 140 |
| `interface_adapter` | 584 / 613 (95.3%) | 63 / 74 |
| `data_access` | 567 / 654 (86.7%) | 171 / 224 |
| `view` | 831 / 953 (87.2%) | 197 / 273 |

- 269 tests, all passing.
- The Entity and Use Case layers have 100% line coverage, as required for Milestone 4.
- Checkstyle uses [`config/checkstyle.xml`](config/checkstyle.xml), based on the Sun checks, with adjustments for the course's package names and our brace style. It reports 243 findings, which we are fixing package by package. The build does not fail on findings yet.

---

## Notes

**Known limitations (by design):**
- The app doesn't track amounts, only whether an ingredient is there and whether it's running low (see API Usage for why).
- If a recipe names an ingredient differently from the fridge item (e.g. "chopped tomatoes" in the recipe, "Tomatoes" in the fridge), the shopping list counts it as missing. `IngredientName` treats different spellings of the same ingredient as equal (see its alias table), but on purpose keeps related ingredients like these apart, so the list never assumes you have something you don't.

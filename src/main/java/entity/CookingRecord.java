package entity;

import java.time.LocalDate;

/**
 * One completed meal, identified by its week and meal slot.
 *
 * @param recipeId the saved recipe ID
 * @param recipeName the name displayed in history
 * @param cookedOn the date the meal was completed
 * @param weekStart the Monday of the planned week
 * @param slot the original meal slot
 */
public record CookingRecord(String recipeId, String recipeName, LocalDate cookedOn,
                            LocalDate weekStart, MealSlot slot) {
}

package net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients;

import net.minecraft.world.item.crafting.Ingredient;
import oshi.util.tuples.Pair;

import java.util.List;

public record ShapedRecipeIngredientData(String[] patterns, List<Pair<String, Ingredient>> itemValues) {
    public boolean isValidPattern() {
        if (patterns.length > 3 || patterns.length < 1) {
            return false;
        }
        for (String pattern : patterns) {
            if (pattern.length() > 3 || pattern.isEmpty()) {
                return false;
            }
        }

        return true;
    }
}

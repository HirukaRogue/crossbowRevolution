package net.tamerstudios.crossbowrevolution.miscelaneous.recipedata;

import net.minecraft.world.item.crafting.Ingredient;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.RecipeResultData;

import java.util.List;

public record ShapelessRecipeData(RecipeResultData resultData, List<Ingredient> ingredients) {
    public boolean isValidIngredients() {
        return !ingredients.isEmpty() && ingredients.size() <= 9;
    }
}

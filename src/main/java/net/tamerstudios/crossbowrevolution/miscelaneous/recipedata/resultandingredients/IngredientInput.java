package net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients;

import net.minecraft.world.item.crafting.Ingredient;

public record IngredientInput(Ingredient ingredient, boolean preserve) {
    public IngredientInput(Ingredient ingredient) {
        this(ingredient, false);
    }
}

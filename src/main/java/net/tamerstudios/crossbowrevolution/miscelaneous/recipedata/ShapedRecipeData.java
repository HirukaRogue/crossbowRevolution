package net.tamerstudios.crossbowrevolution.miscelaneous.recipedata;


import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.RecipeResultData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.ShapedRecipeIngredientData;

public record ShapedRecipeData(RecipeResultData resultData, ShapedRecipeIngredientData ingredientData) {
}

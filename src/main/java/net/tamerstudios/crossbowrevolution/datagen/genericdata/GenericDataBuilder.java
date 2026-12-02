package net.tamerstudios.crossbowrevolution.datagen.genericdata;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.tamerstudios.crossbowrevolution.datagen.genericdata.providers.CrossbowRevolutionDataMapProvider;
import net.tamerstudios.crossbowrevolution.datagen.genericdata.providers.CrossbowRevolutionRecipeProvider;
import net.tamerstudios.crossbowrevolution.miscelaneous.DataMapData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.ShapedRecipeData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.ShapelessRecipeData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.RecipeResultData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.ShapedRecipeIngredientData;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class GenericDataBuilder {
    private static final List<Runnable> buildActions = new ArrayList<>();

    public static GenericDataBuilder toDatamap(DataMapType<?,?> dataMapType, Object key, Object value) {
        buildActions.add(() -> CrossbowRevolutionDataMapProvider.BRAIN.add(() -> new DataMapData(dataMapType, new Pair<>(key, value))));
        return new GenericDataBuilder();
    }

    public static GenericDataBuilder shapelessRecipe(ItemStack result, RecipeCategory category, Item unlocked_by, String recipeName, List<Ingredient> ingredients) {
        buildActions.add(() -> CrossbowRevolutionRecipeProvider.SHAPELESS_RECIPES.add( () -> new ShapelessRecipeData(new RecipeResultData(category, result, unlocked_by, recipeName), ingredients)));
        return new GenericDataBuilder();
    }

    public static GenericDataBuilder shapedRecipe(ItemStack result, RecipeCategory category, Item unlocked_by, String recipeName, ShapedRecipeIngredientData ingredientData) {
        buildActions.add(() -> CrossbowRevolutionRecipeProvider.SHAPED_RECIPES.add(() -> new ShapedRecipeData(new RecipeResultData(category, result, unlocked_by, recipeName), ingredientData)));
        return new GenericDataBuilder();
    }

    public static void build() {
        for (Runnable action : buildActions) {
            action.run();
        }

        buildActions.clear();
    }
}

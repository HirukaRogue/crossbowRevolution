package net.tamerstudios.crossbowrevolution.datagen.genericdata.providers;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.ShapedRecipeData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.ShapelessRecipeData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.RecipeResultData;
import net.tamerstudios.crossbowrevolution.miscelaneous.recipedata.resultandingredients.ShapedRecipeIngredientData;
import org.slf4j.Logger;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class CrossbowRevolutionRecipeProvider extends RecipeProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final List<Supplier<ShapelessRecipeData>> SHAPELESS_RECIPES = new ArrayList<>();
    public static final List<Supplier<ShapedRecipeData>> SHAPED_RECIPES = new ArrayList<>();

    public CrossbowRevolutionRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput, HolderLookup.Provider holderLookup) {
        if (!SHAPELESS_RECIPES.isEmpty()) {
            for (Supplier<ShapelessRecipeData> supplier : SHAPELESS_RECIPES) {
                ShapelessRecipeData data = supplier.get();

                if (!data.isValidIngredients()) {
                    LOGGER.error("Invalid number of ingredients for shapeless recipe: {} (must be between 1 and 9)", data.ingredients().size());
                    continue;
                }

                RecipeResultData result = data.resultData();

                ShapelessRecipeBuilder shaplessRecipe = ShapelessRecipeBuilder.shapeless(result.category(), result.result());

                List<Ingredient> ingredients = data.ingredients();
                for (Ingredient ingredient : ingredients) {
                    shaplessRecipe.requires(ingredient);
                }

                shaplessRecipe.unlockedBy("has_" + result.unlocked_by(), has(result.unlocked_by()));
                shaplessRecipe.save(recipeOutput, result.recipeName());
            }
        }

        if (!SHAPED_RECIPES.isEmpty()) {
            for (Supplier<ShapedRecipeData> supplier : SHAPED_RECIPES) {
                RecipeResultData result = supplier.get().resultData();
                ShapedRecipeIngredientData ingredientData = supplier.get().ingredientData();
                if (ingredientData.isValidPattern()) {
                    ShapedRecipeBuilder shapedRecipe = ShapedRecipeBuilder.shaped(result.category(), result.result());

                    for (String pattern : ingredientData.patterns()) {
                        shapedRecipe.pattern(pattern);
                    }

                    for (Pair<String, Ingredient> ingredientValue : ingredientData.itemValues()) {
                        shapedRecipe.define(ingredientValue.getA().charAt(0), ingredientValue.getB());
                    }

                    shapedRecipe.unlockedBy("has_" + result.unlocked_by(), has(result.unlocked_by()));
                    shapedRecipe.save(recipeOutput, result.recipeName());
                    continue;
                }

                LOGGER.error("Invalid Recipe pattern: {}", Arrays.toString(supplier.get().ingredientData().patterns()));
            }
        }

    }
}

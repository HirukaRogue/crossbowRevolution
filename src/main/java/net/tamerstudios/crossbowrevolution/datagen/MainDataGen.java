package net.tamerstudios.crossbowrevolution.datagen;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockLootTableProvider;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockStateProvider;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockTagProvider;
import net.tamerstudios.crossbowrevolution.datagen.genericdata.providers.CrossbowRevolutionDataMapProvider;
import net.tamerstudios.crossbowrevolution.datagen.genericdata.providers.CrossbowRevolutionRecipeProvider;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.ItemDataBuilder;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider.PotionBaseTexture;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider.PotionAmmoModelType;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemTagProvider;
import net.tamerstudios.crossbowrevolution.miscelaneous.tagdata.TagForItems;
import net.tamerstudios.crossbowrevolution.registries.AmmoRegistries;
import net.tamerstudios.crossbowrevolution.registries.CrossbowItemRegistries;
import net.tamerstudios.crossbowrevolution.tags.CrossbowRevolutionTags;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = CrossbowRevolutionMain.MOD_ID)
public class MainDataGen {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator data = event.getGenerator();
        PackOutput output = data.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();

        try {
            //block stuffs
            var lootProviderEntry = new LootTableProvider.SubProviderEntry(
                    CrossbowRevolutionBlockLootTableProvider::new,
                    LootContextParamSets.BLOCK
            );

            data.addProvider(event.includeServer(), new LootTableProvider(output, Collections.emptySet(),
                    List.of(lootProviderEntry), provider));

            BlockTagsProvider blockTagsProvider = new CrossbowRevolutionBlockTagProvider(output, provider, helper);
            data.addProvider(event.includeServer(), blockTagsProvider);

            data.addProvider(event.includeClient(), new CrossbowRevolutionBlockStateProvider(output, helper));

            //item stuffs
            data.addProvider(event.includeClient(), new CrossbowRevolutionItemModelProvider(output, helper));

            data.addProvider(event.includeServer(), new CrossbowRevolutionItemTagProvider(output, provider, blockTagsProvider.contentsGetter(), helper));

            //generic stuff
            data.addProvider(event.includeServer(), new CrossbowRevolutionRecipeProvider(output, provider));
            data.addProvider(event.includeServer(), new CrossbowRevolutionDataMapProvider(output, provider));
        } catch (Exception e) {
            throw new RuntimeException("Error while gathering data for CrossbowRevolution mod", e);
        }

        storeData();
    }

    private static void storeData() {
        LOGGER.info("Starting registering on datagen...");
        try {
            LOGGER.info("Registering stuffs...");
            //
            //  Crossbows
            //

            //Hand Crossbow
            ItemDataBuilder.item(CrossbowItemRegistries.HAND_CROSSBOW.get())
                    .normalCrossbowItem(1, PotionBaseTexture.ITEM_SPECIFIC)
                    .addToTag(CrossbowRevolutionTags.Items.CROSSBOWS)
                    .build();

            //Heavy Crossbow
            ItemDataBuilder.item(CrossbowItemRegistries.HEAVY_CROSSBOW.get())
                    .normalCrossbowItem(3, PotionBaseTexture.GLOBAL)
                    .addToTag(CrossbowRevolutionTags.Items.CROSSBOWS)
                    .build();

            //Cranequin Crossbows
            ItemDataBuilder.item(CrossbowItemRegistries.NORMAL_CRANEQUIN.get())
                    .cranequinCrossbowItem(4, PotionBaseTexture.GLOBAL)
                    .addToTag(CrossbowRevolutionTags.Items.CROSSBOWS)
                    .build();

            ItemDataBuilder.item(CrossbowItemRegistries.HEAVY_CRANEQUIN.get())
                    .cranequinCrossbowItem(4, PotionBaseTexture.GLOBAL)
                    .addToTag(CrossbowRevolutionTags.Items.CROSSBOWS)
                    .build();

            //Semi-auto Crossbow
            ItemDataBuilder.item(CrossbowItemRegistries.SEMI_AUTO_CROSSBOW.get())
                    .semiAutoCrossbowItem(2, PotionBaseTexture.ITEM_SPECIFIC)
                    .addToTag(CrossbowRevolutionTags.Items.CROSSBOWS)
                    .build();

            //
            //  Ammo
            //

            //Bolts
            ItemDataBuilder.item(AmmoRegistries.BOLT.get())
                    .basicItem()
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.IRON_BOLT.get())
                    .basicItem()
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.DIAMOND_BOLT.get())
                    .basicItem()
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.POTION_BOLT.get())
                    .potionAmmoItem(PotionAmmoModelType.BOLT)
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.ENCHANTED_BOLT.get())
                    .basicItem()
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.BOMB_BOLT.get())
                    .basicItem()
                    .addToTag(CrossbowRevolutionTags.Items.BOLTS)
                    .build();

            //Arrows
            ItemDataBuilder.item(AmmoRegistries.IRON_ARROW.get())
                    .basicItem()
                    .addToTag(ItemTags.ARROWS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.DIAMOND_ARROW.get())
                    .basicItem()
                    .addToTag(ItemTags.ARROWS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.POTION_ARROW.get())
                    .potionAmmoItem(PotionAmmoModelType.ARROW)
                    .addToTag(ItemTags.ARROWS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.ENCHANTED_ARROW.get())
                    .basicItem()
                    .addToTag(ItemTags.ARROWS)
                    .build();

            ItemDataBuilder.item(AmmoRegistries.BOMB_ARROW.get())
                    .basicItem()
                    .addToTag(ItemTags.ARROWS)
                    .build();

            LOGGER.info("Datagen complete!");
        } catch (Exception e) {
            LOGGER.error("Fatal error on storing data", e);
            throw new RuntimeException(e);
        }
    }
}
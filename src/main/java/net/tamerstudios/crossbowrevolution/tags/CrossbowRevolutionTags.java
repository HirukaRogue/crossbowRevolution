package net.tamerstudios.crossbowrevolution.tags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;

public class CrossbowRevolutionTags {
    public static class Blocks {
        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(CrossbowRevolutionMain.MOD_ID, name));
        }
    }

    public static class Items {
        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(CrossbowRevolutionMain.MOD_ID, name));
        }

        //ammo
        public static final TagKey<Item> BOLTS = createTag("bolts");
        public static final TagKey<Item> BEARINGS_AND_STONES = createTag("bearings_and_stones");

        //shooting devices
        public static final TagKey<Item> CROSSBOWS = createTag("crossbows");
        public static final TagKey<Item> SLING = createTag("slings");
        public static final TagKey<Item> BOWS = createTag("bows");
    }
}

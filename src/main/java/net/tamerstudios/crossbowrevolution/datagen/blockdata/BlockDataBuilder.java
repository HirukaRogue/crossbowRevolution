package net.tamerstudios.crossbowrevolution.datagen.blockdata;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockLootTableProvider;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockStateProvider;
import net.tamerstudios.crossbowrevolution.datagen.blockdata.providers.CrossbowRevolutionBlockTagProvider;
import net.tamerstudios.crossbowrevolution.miscelaneous.DropData;
import net.tamerstudios.crossbowrevolution.miscelaneous.tagdata.TagForBlocks;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class BlockDataBuilder {
    private Block block;
    private boolean hasBlockState = false;

    private final List<Runnable> buildActions = new ArrayList<>();

    private BlockDataBuilder(Block block) {
        this.block = block;
    }

    public static BlockDataBuilder block(Block block) {
        return new BlockDataBuilder(block);
    }

    public BlockDataBuilder dropSelf() {
        buildActions.add(() -> CrossbowRevolutionBlockLootTableProvider.DROPSELF.add(() -> this.block));
        return this;
    }

    public BlockDataBuilder dropOther(Block block) {
        buildActions.add(() -> CrossbowRevolutionBlockLootTableProvider.DROP_OTHER.add(() -> new Pair<>(this.block, block)));
        return this;
    }

    public BlockDataBuilder cubeAll() {
        if (!hasBlockState) {
            buildActions.add(() -> CrossbowRevolutionBlockStateProvider.CUBE_ALL.add(() -> this.block));
            this.hasBlockState = true;
            return this;
        }

        throw new IllegalArgumentException("A block cannot have more than one block state, block: " + this.block);
    }

    public BlockDataBuilder addToTag(TagKey<Block> tag) {
        buildActions.add(() -> CrossbowRevolutionBlockTagProvider.BRAIN.add(() -> new TagForBlocks(this.block, tag)));
        return this;
    }

    public BlockDataBuilder setDropRange(ItemLike drop, int min, int max) {
        buildActions.add(() -> CrossbowRevolutionBlockLootTableProvider.BLOCK_DROPS.add(() -> new DropData(this.block, drop, min, max)));
        return this;
    }

    public void build() {
        for (Runnable action : buildActions) {
            action.run();
        }
        buildActions.clear();
    }
}


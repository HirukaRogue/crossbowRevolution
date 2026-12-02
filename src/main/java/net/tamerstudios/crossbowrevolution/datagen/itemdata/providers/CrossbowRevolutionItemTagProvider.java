package net.tamerstudios.crossbowrevolution.datagen.itemdata.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.miscelaneous.tagdata.TagForItems;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class CrossbowRevolutionItemTagProvider extends ItemTagsProvider {
    public static final List<Supplier<TagForItems>> BRAIN = new ArrayList<>();

    public CrossbowRevolutionItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, CrossbowRevolutionMain.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        if (!BRAIN.isEmpty()) {
            for (Supplier<TagForItems> supplier : BRAIN) {
                this.tag(supplier.get().tagKey()).add(supplier.get().item());
            }
        }
    }
}

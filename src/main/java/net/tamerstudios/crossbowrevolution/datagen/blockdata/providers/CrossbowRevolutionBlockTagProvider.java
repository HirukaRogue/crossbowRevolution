package net.tamerstudios.crossbowrevolution.datagen.blockdata.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.miscelaneous.tagdata.TagForBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class CrossbowRevolutionBlockTagProvider extends BlockTagsProvider {
    public static final List<Supplier<TagForBlocks>> BRAIN = new ArrayList<>();

    public CrossbowRevolutionBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, CrossbowRevolutionMain.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        if (!BRAIN.isEmpty()) {
            for (Supplier<TagForBlocks> supplier : BRAIN) {
                this.tag(supplier.get().tagKey()).add(supplier.get().block());
            }
        }
    }
}

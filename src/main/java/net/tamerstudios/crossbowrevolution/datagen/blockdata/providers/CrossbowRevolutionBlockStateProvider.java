package net.tamerstudios.crossbowrevolution.datagen.blockdata.providers;

import com.mojang.logging.LogUtils;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CrossbowRevolutionBlockStateProvider extends BlockStateProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final List<Supplier<Block>> CUBE_ALL = new ArrayList<>();

    public CrossbowRevolutionBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, CrossbowRevolutionMain.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        if (!CUBE_ALL.isEmpty()) {
            for (Supplier<Block> supplier : CUBE_ALL) {
                simpleBlockWithItem(supplier.get(), cubeAll(supplier.get()));
            }
        }
    }
}

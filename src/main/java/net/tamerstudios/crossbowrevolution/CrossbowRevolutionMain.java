
package net.tamerstudios.crossbowrevolution;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

import net.tamerstudios.crossbowrevolution.registries.CrossbowItemRegistries;

@Mod(CrossbowRevolutionMain.MOD_ID)
public final class CrossbowRevolutionMain {

    public static final String MOD_ID = "crossbowrevolution";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CrossbowRevolutionMain(IEventBus modEventBus, ModContainer modContainer) {
        // Register mod items.
        CrossbowItemRegistries.register(modEventBus);

        // Register mod configuration.
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}

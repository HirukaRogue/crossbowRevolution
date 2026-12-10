
package net.tamerstudios.crossbowrevolution;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

import net.tamerstudios.crossbowrevolution.registries.CrossbowItemRegistries;
import net.tamerstudios.crossbowrevolution.registries.AmmoRegistries;
import net.tamerstudios.crossbowrevolution.events.AmmoDamageHandler;

@Mod(CrossbowRevolutionMain.MOD_ID)
public final class CrossbowRevolutionMain {

    public static final String MOD_ID = "crossbowrevolution";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CrossbowRevolutionMain(IEventBus modEventBus, ModContainer modContainer) {
        // Register mod items.
        CrossbowItemRegistries.register(modEventBus);
        AmmoRegistries.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(AmmoDamageHandler::onLivingIncomingDamage);

        // Register mod configuration.
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}

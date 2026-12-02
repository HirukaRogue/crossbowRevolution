package net.tamerstudios.crossbowrevolution.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.registries.CrossbowItemRegistries;

@EventBusSubscriber(
        modid = CrossbowRevolutionMain.MOD_ID,
        value = Dist.CLIENT
)
public final class CrossbowRevolutionClient {

    public CrossbowRevolutionClient(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(
                CrossbowClientExtensions.INSTANCE,
                CrossbowItemRegistries.HAND_CROSSBOW.get(),
                CrossbowItemRegistries.HEAVY_CROSSBOW.get(),
                CrossbowItemRegistries.NORMAL_CRANEQUIN.get(),
                CrossbowItemRegistries.HEAVY_CRANEQUIN.get()
        );
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CrossbowRevolutionMain.LOGGER.info("Crossbow Revolution client initialized.");
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HAND_CROSSBOW.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HEAVY_CROSSBOW.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.NORMAL_CRANEQUIN.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HEAVY_CRANEQUIN.get());
            CrossbowRevolutionMain.LOGGER.info(
                    "Minecraft username: {}",
                    Minecraft.getInstance().getUser().getName()
            );
        });
    }
}
package net.tamerstudios.crossbowrevolution.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.registries.AmmoRegistries;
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
                CrossbowItemRegistries.HEAVY_CRANEQUIN.get(),
                CrossbowItemRegistries.SEMI_AUTO_CROSSBOW.get()
        );
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 1) {
                return -1;
            }
            PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
            return potionContents == null ? -1 : potionContents.getColor();
        }, AmmoRegistries.POTION_ARROW.get(), AmmoRegistries.POTION_BOLT.get());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CrossbowRevolutionMain.LOGGER.info("Crossbow Revolution client initialized.");
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HAND_CROSSBOW.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HEAVY_CROSSBOW.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.NORMAL_CRANEQUIN.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.HEAVY_CRANEQUIN.get());
            CrossbowItemModelProperties.register(CrossbowItemRegistries.SEMI_AUTO_CROSSBOW.get());
            CrossbowRevolutionMain.LOGGER.info(
                    "Minecraft username: {}",
                    Minecraft.getInstance().getUser().getName()
            );
        });
    }
}
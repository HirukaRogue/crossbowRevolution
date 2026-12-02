package net.tamerstudios.crossbowrevolution.client.renderer;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(
        modid = CrossbowRevolutionMain.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class SemiAutoCrossbowKeyMappings {
    public static final KeyMapping RELOAD = new KeyMapping(
            "key.crossbowrevolution.reload_semi_auto",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.crossbowrevolution"
    );

    private SemiAutoCrossbowKeyMappings() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(RELOAD);
    }
}
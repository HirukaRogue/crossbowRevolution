package net.tamerstudios.crossbowrevolution.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;

@EventBusSubscriber(
        modid = CrossbowRevolutionMain.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD
)
public final class CrossbowRevolutionNetwork {
    private CrossbowRevolutionNetwork() {
    }

    @SubscribeEvent
    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                ReloadSemiAutoCrossbowPayload.TYPE,
                ReloadSemiAutoCrossbowPayload.STREAM_CODEC,
                ReloadSemiAutoCrossbowPayload::handle
        );
    }
}
package net.tamerstudios.crossbowrevolution.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.item.crossbows.SemiAutoCrossbow;
import net.tamerstudios.crossbowrevolution.network.ReloadSemiAutoCrossbowPayload;

@EventBusSubscriber(
        modid = CrossbowRevolutionMain.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME,
        value = Dist.CLIENT
)
public final class SemiAutoCrossbowKeyHandler {
    private SemiAutoCrossbowKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.isUsingItem()) {
            ItemStack useItem = minecraft.player.getUseItem();
            if (useItem.getItem() instanceof SemiAutoCrossbow crossbow
                    && (crossbow.isCharged(useItem) || minecraft.player.getProjectile(useItem).isEmpty())) {
                minecraft.player.stopUsingItem();
            }
        }

        while (SemiAutoCrossbowKeyMappings.RELOAD.consumeClick()) {
            if (minecraft.player == null || minecraft.gameMode == null || minecraft.screen != null) {
                continue;
            }

            ItemStack itemStack = minecraft.player.getMainHandItem();
            if (itemStack.getItem() instanceof SemiAutoCrossbow crossbow
                    && !crossbow.isCharged(itemStack)
                    && !minecraft.player.isUsingItem()
                    && !minecraft.player.getProjectile(itemStack).isEmpty()) {
                minecraft.player.startUsingItem(InteractionHand.MAIN_HAND);
                PacketDistributor.sendToServer(new ReloadSemiAutoCrossbowPayload());
            }
        }
    }
}
package net.tamerstudios.crossbowrevolution.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.item.crossbows.SemiAutoCrossbow;

public record ReloadSemiAutoCrossbowPayload() implements CustomPacketPayload {
    public static final Type<ReloadSemiAutoCrossbowPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CrossbowRevolutionMain.MOD_ID, "reload_semi_auto_crossbow")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ReloadSemiAutoCrossbowPayload> STREAM_CODEC =
            StreamCodec.unit(new ReloadSemiAutoCrossbowPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ReloadSemiAutoCrossbowPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || player.isUsingItem() || player.isSpectator()) {
                return;
            }

            ItemStack itemStack = player.getMainHandItem();
            if (itemStack.getItem() instanceof SemiAutoCrossbow crossbow
                    && !crossbow.isCharged(itemStack)
                    && !player.getProjectile(itemStack).isEmpty()) {
                player.startUsingItem(InteractionHand.MAIN_HAND);
            }
        });
    }
}
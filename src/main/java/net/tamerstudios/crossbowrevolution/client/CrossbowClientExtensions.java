package net.tamerstudios.crossbowrevolution.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimationConfig;
import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimationHandler;
import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimationState;

import net.tamerstudios.crossbowrevolution.client.renderer.CrossbowArmPose;
import net.tamerstudios.crossbowrevolution.client.renderer.CrossbowItemRenderer;
import net.tamerstudios.crossbowrevolution.item.crossbows.CranequinCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.NormalCrossbow;

import com.mojang.blaze3d.vertex.PoseStack;

public final class CrossbowClientExtensions
        implements IClientItemExtensions {

    public static final CrossbowClientExtensions INSTANCE =
            new CrossbowClientExtensions();

    private CrossbowClientExtensions() {}

    @Override
    public boolean applyForgeHandTransform(
            PoseStack poseStack,
            LocalPlayer player,
            HumanoidArm arm,
            ItemStack itemInHand,
            float partialTick,
            float equipProcess,
            float swingProcess
    ) {
        InteractionHand usedHand = player.getUsedItemHand();

        HumanoidArm usingArm =
                usedHand == InteractionHand.MAIN_HAND
                        ? player.getMainArm()
                        : player.getMainArm().getOpposite();

        boolean isUsingThisHand =
                player.isUsingItem()
                        && player.getUseItem().getItem() == itemInHand.getItem()
                        && usingArm == arm;

        CrossbowAnimationState state =
                CrossbowAnimationHandler.getState(
                        itemInHand,
                        player,
                        isUsingThisHand ? partialTick : 0.0F,
                        CrossbowAnimationConfig.DEFAULT
                );

        if (state.charged()
                && (itemInHand.getItem() instanceof CranequinCrossbow
                || itemInHand.getItem() instanceof NormalCrossbow crossbow
                && crossbow.getFirstPersonHoldStyle() == NormalCrossbow.FirstPersonHoldStyle.TWO_HANDED)) {
            CrossbowItemRenderer.applyLoadedTwoHandedTransform(poseStack, arm);
        }

        if (!state.isPulling()) {
            return false;
        }

        CrossbowItemRenderer.applyFirstPersonTransform(
                poseStack,
                arm,
                equipProcess,
                swingProcess,
                state
        );

        // Use the custom hand transform only during the pull animation.
        return true;
    }

    @Override
    public HumanoidModel.ArmPose getArmPose(
            LivingEntity entity,
            InteractionHand hand,
            ItemStack stack
    ) {
        return CrossbowArmPose.getPose(entity, hand, stack);
    }
}
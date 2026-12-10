package net.tamerstudios.crossbowrevolution.animation;

import net.minecraft.util.Mth;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;

import net.tamerstudios.crossbowrevolution.item.crossbows.NormalCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.CranequinCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.SemiAutoCrossbow;

public final class CrossbowAnimationHandler {

    private CrossbowAnimationHandler() {}

    public static CrossbowAnimationState getState(
            ItemStack stack,
            LivingEntity entity,
            float partialTicks
    ) {
        return getState(
                stack,
                entity,
                partialTicks,
                CrossbowAnimationConfig.DEFAULT
        );
    }

    public static CrossbowAnimationState getState(
            ItemStack stack,
            LivingEntity entity,
            float partialTicks,
            CrossbowAnimationConfig config
    ) {
        boolean charged = isCharged(stack);

        if (charged) {
            return new CrossbowAnimationState(
                    1.0F,
                    config.phases().size() - 1,
                    1.0F,
                    config.phases().getLast().textureStage(),
                    true,
                    false
            );
        }

        boolean charging =
                entity.isUsingItem()
                        && !entity.getUseItem().isEmpty()
                        && entity.getUseItem().getItem() == stack.getItem();

        if (!charging) {
            return CrossbowAnimationState.idle();
        }

        int chargeDuration = getChargeDuration(stack, entity);

        if (chargeDuration <= 0) {
            return CrossbowAnimationState.idle();
        }

        /*
         * getUseDuration() in your custom crossbows adds 3 ticks.
         * The charge duration itself does not include those extra ticks.
         */
        float elapsed =
                stack.getUseDuration(entity)
                        - entity.getUseItemRemainingTicks()
                        + partialTicks
                        - 1.0F;

        float progress = Mth.clamp(
                elapsed / chargeDuration,
                0.0F,
                1.0F
        );

        CrossbowPullPhase phase = config.getPhase(progress);

        int phaseIndex = config.phases().indexOf(phase);

        if (phaseIndex < 0) {
            phaseIndex = 0;
        }

        return new CrossbowAnimationState(
                progress,
                phaseIndex,
                phase.getProgress(progress),
                phase.textureStage(),
                false,
                true
        );
    }

    private static int getChargeDuration(
            ItemStack stack,
            LivingEntity entity
    ) {
        if (stack.getItem() instanceof NormalCrossbow crossbow) {
            return crossbow.getChargeDuration(stack, entity);
        }

        if (stack.getItem() instanceof CranequinCrossbow crossbow) {
            return crossbow.getChargeDuration(stack, entity);
        }

        return 0;
    }

    private static boolean isCharged(ItemStack stack) {
        if (stack.getItem() instanceof NormalCrossbow) {
            return NormalCrossbow.isCharged(stack);
        }

        if (stack.getItem() instanceof CranequinCrossbow) {
            return CranequinCrossbow.isCharged(stack);
        }

        if (stack.getItem() instanceof SemiAutoCrossbow) {
            return !stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty();
        }

        return false;
    }
}
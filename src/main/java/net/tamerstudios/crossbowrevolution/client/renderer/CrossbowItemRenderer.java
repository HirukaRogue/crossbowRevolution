package net.tamerstudios.crossbowrevolution.client.renderer;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimation;
import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimationState;

public final class CrossbowItemRenderer {

    private CrossbowItemRenderer() {}

    public static void applyFirstPersonTransform(
            PoseStack poseStack,
            HumanoidArm arm,
            float equipProgress,
            float swingProgress,
            CrossbowAnimationState state
    ) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;

        /*
         * Base first-person equip position.
         */
        poseStack.translate(
                side * 0.56F,
                -0.52F - equipProgress * 0.6F,
                -0.72F
        );

        poseStack.mulPose(
                Axis.YP.rotationDegrees(side * 45.0F)
        );

        /*
         * Swing animation.
         */
        float swing = CrossbowAnimation.clamp(swingProgress);

        if (swing > 0.0F) {
            float swingSin = Mth.sin(
                    Mth.sqrt(swing) * Mth.PI
            );

            float swingX = -0.4F * swingSin;
            float swingY = 0.2F * Mth.sin(
                    Mth.sqrt(swing) * Mth.PI * 2.0F
            );
            float swingZ = -0.2F * Mth.sin(
                    swing * Mth.PI
            );

            poseStack.translate(
                    side * swingX,
                    swingY,
                    swingZ
            );
        }

        /*
         * Charging pose.
         */
        if (state.isPulling()) {
            applyChargingTransform(
                    poseStack,
                    side,
                    state
            );
            return;
        }
    }

    public static void applyLoadedTwoHandedTransform(
            PoseStack poseStack,
            HumanoidArm arm
    ) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;

        poseStack.translate(
                side * -0.56F,
                0.0F,
                0.0F
        );
    }

    private static void applyChargingTransform(
            PoseStack poseStack,
            int side,
            CrossbowAnimationState state
    ) {
        float progress = state.progress();
        float phaseProgress = CrossbowAnimation.smoothStep(
                state.phaseProgress()
        );

        poseStack.translate(
                side * -0.4785682F,
                -0.094387F,
                0.05731531F
        );

        poseStack.mulPose(
                Axis.XP.rotationDegrees(-11.935F)
        );

        poseStack.mulPose(
                Axis.YP.rotationDegrees(side * 65.3F)
        );

        poseStack.mulPose(
                Axis.ZP.rotationDegrees(side * -9.785F)
        );

        /*
         * Pull movement.
         */
        float pullMovement = Mth.sin(
                progress * Mth.PI
        );

        poseStack.translate(
                0.0F,
                pullMovement * 0.004F,
                progress * 0.04F
        );

        /*
         * Extend the crossbow slightly while pulling.
         */
        poseStack.scale(
                1.0F,
                1.0F,
                1.0F + progress * 0.2F
        );

        /*
         * Small movement within each configurable phase.
         */
        poseStack.translate(
                0.0F,
                phaseProgress * 0.002F,
                0.0F
        );

        poseStack.mulPose(
                Axis.YN.rotationDegrees(side * 45.0F)
        );
    }

}
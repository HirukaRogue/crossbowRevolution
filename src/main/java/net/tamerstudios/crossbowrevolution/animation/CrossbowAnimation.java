package net.tamerstudios.crossbowrevolution.animation;

import net.minecraft.util.Mth;

public final class CrossbowAnimation {

    private CrossbowAnimation() {}

    public static float clamp(float value) {
        return Mth.clamp(value, 0.0F, 1.0F);
    }

    public static float smoothStep(float value) {
        float t = clamp(value);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float lerp(
            float start,
            float end,
            float progress
    ) {
        return Mth.lerp(clamp(progress), start, end);
    }

    public static float easeOutCubic(float value) {
        float t = 1.0F - clamp(value);
        return 1.0F - t * t * t;
    }

    public static float swingOffset(float swingProgress) {
        return Mth.sin(
                Mth.sqrt(clamp(swingProgress)) * Mth.PI
        );
    }
}
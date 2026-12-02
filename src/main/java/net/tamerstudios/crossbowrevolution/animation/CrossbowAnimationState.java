package net.tamerstudios.crossbowrevolution.animation;

public record CrossbowAnimationState(
        float progress,
        int phaseIndex,
        float phaseProgress,
        int textureStage,
        boolean charged,
        boolean charging
) {
    public static CrossbowAnimationState idle() {
        return new CrossbowAnimationState(
                0.0F,
                0,
                0.0F,
                -1,
                false,
                false
        );
    }

    public boolean isPulling() {
        return charging && !charged;
    }

    public boolean isComplete() {
        return charged || progress >= 1.0F;
    }
}
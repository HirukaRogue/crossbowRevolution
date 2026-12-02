package net.tamerstudios.crossbowrevolution.animation;

public record CrossbowPullPhase(
        String name,
        float start,
        float end,
        int textureStage
) {
    public CrossbowPullPhase {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Phase name cannot be empty");
        }

        if (start < 0.0F || end > 1.0F || start >= end) {
            throw new IllegalArgumentException(
                    "Phase range must satisfy 0 <= start < end <= 1"
            );
        }
    }

    public boolean contains(float progress) {
        return progress >= start && progress <= end;
    }

    public float getProgress(float progress) {
        return Math.clamp(
                (progress - start) / (end - start),
                0.0F,
                1.0F
        );
    }
}
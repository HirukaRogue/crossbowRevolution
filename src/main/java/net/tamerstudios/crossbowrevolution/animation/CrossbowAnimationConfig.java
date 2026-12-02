package net.tamerstudios.crossbowrevolution.animation;

import java.util.List;

public record CrossbowAnimationConfig(
        List<CrossbowPullPhase> phases
) {
    public CrossbowAnimationConfig {
        if (phases == null || phases.isEmpty()) {
            throw new IllegalArgumentException(
                    "An animation must have at least one phase"
            );
        }

        phases = List.copyOf(phases);
    }

    public static CrossbowAnimationConfig DEFAULT =
            new CrossbowAnimationConfig(List.of(
                    new CrossbowPullPhase("pull_0", 0.00F, 0.25F, 0),
                    new CrossbowPullPhase("pull_1", 0.25F, 0.50F, 1),
                    new CrossbowPullPhase("pull_2", 0.50F, 0.75F, 2),
                    new CrossbowPullPhase("pull_3", 0.75F, 1.00F, 3)
            ));

    public CrossbowPullPhase getPhase(float progress) {
        float clamped = Math.clamp(progress, 0.0F, 1.0F);

        for (int i = 0; i < phases.size(); i++) {
            CrossbowPullPhase phase = phases.get(i);

            if (clamped < phase.end()
                    || i == phases.size() - 1) {
                return phase;
            }
        }

        return phases.getLast();
    }

    public static CrossbowAnimationConfig create(
            CrossbowPullPhase... phases
    ) {
        return new CrossbowAnimationConfig(List.of(phases));
    }
}
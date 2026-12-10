package net.tamerstudios.crossbowrevolution.events;

import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tamerstudios.crossbowrevolution.item.ammo.AmmoProjectile;

public class AmmoDamageHandler {
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof AmmoProjectile projectile) {
            float armorPenetration = projectile.getArmorPenetration();
            if (armorPenetration > 0.0F) {
                event.addReductionModifier(
                        DamageContainer.Reduction.ARMOR,
                        (container, armorReduction) -> armorReduction * (1.0F - armorPenetration)
                );
            }
        }
    }
}
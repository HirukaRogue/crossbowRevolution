package net.tamerstudios.crossbowrevolution.item.ammo;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

public class AmmoProjectile extends Arrow {
    private static final float BOLT_VELOCITY_MULTIPLIER = 1.2F;
    private static final float BOMB_EXPLOSION_RADIUS = 2.5F;

    private final float velocityMultiplier;
    private final float armorPenetration;
    private final boolean explosive;

    public AmmoProjectile(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon, float baseDamage, boolean bolt, float armorPenetration) {
        this(level, owner, pickupItemStack, firedFromWeapon, baseDamage, bolt, armorPenetration, false);
    }

    public AmmoProjectile(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon, float baseDamage, boolean bolt, float armorPenetration, boolean explosive) {
        super(level, owner, pickupItemStack, firedFromWeapon);
        this.setBaseDamage(baseDamage);
        this.velocityMultiplier = bolt ? BOLT_VELOCITY_MULTIPLIER : 1.0F;
        this.armorPenetration = armorPenetration;
        this.explosive = explosive;
    }

    public AmmoProjectile(Level level, double x, double y, double z, ItemStack pickupItemStack, float baseDamage, boolean bolt, float armorPenetration) {
        this(level, x, y, z, pickupItemStack, baseDamage, bolt, armorPenetration, false);
    }

    public AmmoProjectile(Level level, double x, double y, double z, ItemStack pickupItemStack, float baseDamage, boolean bolt, float armorPenetration, boolean explosive) {
        super(level, x, y, z, pickupItemStack, null);
        this.setBaseDamage(baseDamage);
        this.velocityMultiplier = bolt ? BOLT_VELOCITY_MULTIPLIER : 1.0F;
        this.armorPenetration = armorPenetration;
        this.explosive = explosive;
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * this.velocityMultiplier, inaccuracy);
    }

    public float getArmorPenetration() {
        return this.armorPenetration;
    }

    @Override
    protected void onHit(HitResult result) {
        if (!this.explosive || result.getType() == HitResult.Type.MISS) {
            super.onHit(result);
            return;
        }

        if (!this.level().isClientSide) {
            this.level().explode(
                    this,
                    result.getLocation().x,
                    result.getLocation().y,
                    result.getLocation().z,
                    BOMB_EXPLOSION_RADIUS,
                    Level.ExplosionInteraction.TNT
            );
        }
        this.discard();
    }
}
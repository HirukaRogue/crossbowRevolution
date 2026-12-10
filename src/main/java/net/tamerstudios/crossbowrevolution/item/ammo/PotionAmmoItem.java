package net.tamerstudios.crossbowrevolution.item.ammo;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PotionAmmoItem extends ArrowItem {
    public static final String LINGERING_TAG = "crossbowrevolution_lingering";

    private static final float ARROW_RADIUS = 6.0F;
    private static final float BOLT_RADIUS = 2.5F;
    private static final int ARROW_CLOUD_DURATION = 540;
    private static final int BOLT_CLOUD_DURATION = 660;

    private final boolean bolt;

    public PotionAmmoItem(Properties properties, boolean bolt) {
        super(properties);
        this.bolt = bolt;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        return new PotionProjectile(
                level,
                shooter,
                ammo.copyWithCount(1),
                weapon,
                this.bolt ? BOLT_RADIUS : ARROW_RADIUS,
                this.bolt ? BOLT_CLOUD_DURATION : ARROW_CLOUD_DURATION
        );
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        PotionProjectile arrow = new PotionProjectile(
                level,
                position.x(),
                position.y(),
                position.z(),
                stack.copyWithCount(1),
                this.bolt ? BOLT_RADIUS : ARROW_RADIUS,
                this.bolt ? BOLT_CLOUD_DURATION : ARROW_CLOUD_DURATION
        );
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
        if (potionContents != null) {
            potionContents.addPotionTooltip(tooltipComponents::add, isLingering(stack) ? 0.25F : 1.0F, context.tickRate());
        }
    }

    public static boolean isLingering(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(LINGERING_TAG);
    }

    private static class PotionProjectile extends Arrow {
        private final float effectRadius;
        private final int cloudDuration;

        private PotionProjectile(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon, float effectRadius, int cloudDuration) {
            super(level, owner, pickupItemStack, firedFromWeapon);
            this.effectRadius = effectRadius;
            this.cloudDuration = cloudDuration;
        }

        private PotionProjectile(Level level, double x, double y, double z, ItemStack pickupItemStack, float effectRadius, int cloudDuration) {
            super(level, x, y, z, pickupItemStack, null);
            this.effectRadius = effectRadius;
            this.cloudDuration = cloudDuration;
        }

        @Override
        protected void doPostHurtEffects(LivingEntity living) {
        }

        @Override
        protected void onHit(HitResult result) {
            super.onHit(result);
            if (this.level().isClientSide) {
                return;
            }

            ItemStack ammo = this.getPickupItemStackOrigin();
            PotionContents potionContents = ammo.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (potionContents.is(Potions.WATER)) {
                this.applyWater(result.getLocation());
            } else if (potionContents.hasEffects()) {
                if (PotionAmmoItem.isLingering(ammo)) {
                    this.createAreaEffectCloud(potionContents, result.getLocation());
                } else {
                    Entity directHit = result instanceof EntityHitResult entityHitResult ? entityHitResult.getEntity() : null;
                    this.applySplash(potionContents.getAllEffects(), directHit, result.getLocation());
                }
            }

            int event = potionContents.potion().isPresent() && potionContents.potion().get().value().hasInstantEffects() ? 2007 : 2002;
            this.level().levelEvent(event, this.blockPosition(), potionContents.getColor());
        }

        private void applySplash(Iterable<MobEffectInstance> effects, @Nullable Entity directHit, Vec3 center) {
            AABB bounds = new AABB(
                    center.x - this.effectRadius,
                    center.y - this.effectRadius,
                    center.z - this.effectRadius,
                    center.x + this.effectRadius,
                    center.y + this.effectRadius,
                    center.z + this.effectRadius
            );
            List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, bounds);
            for (LivingEntity living : entities) {
                if (!living.isAffectedByPotions()) {
                    continue;
                }

                double distanceSqr = living.distanceToSqr(center.x, center.y, center.z);
                if (distanceSqr >= (double)(this.effectRadius * this.effectRadius)) {
                    continue;
                }

                double intensity = living == directHit ? 1.0 : 1.0 - Math.sqrt(distanceSqr) / this.effectRadius;
                for (MobEffectInstance effect : effects) {
                    Holder<MobEffect> holder = effect.getEffect();
                    if (holder.value().isInstantenous()) {
                        holder.value().applyInstantenousEffect(this, this.getOwner(), living, effect.getAmplifier(), intensity);
                    } else {
                        int duration = effect.mapDuration(value -> (int)(intensity * value + 0.5));
                        MobEffectInstance scaledEffect = new MobEffectInstance(
                                holder,
                                duration,
                                effect.getAmplifier(),
                                effect.isAmbient(),
                                effect.isVisible()
                        );
                        if (!scaledEffect.endsWithin(20)) {
                            living.addEffect(scaledEffect, this.getEffectSource());
                        }
                    }
                }
            }
        }

        private void createAreaEffectCloud(PotionContents potionContents, Vec3 position) {
            AreaEffectCloud cloud = new AreaEffectCloud(this.level(), position.x, position.y, position.z);
            if (this.getOwner() instanceof LivingEntity owner) {
                cloud.setOwner(owner);
            }
            cloud.setRadius(this.effectRadius);
            cloud.setRadiusOnUse(0.0F);
            cloud.setRadiusPerTick(0.0F);
            cloud.setWaitTime(10);
            cloud.setDuration(this.cloudDuration);
            cloud.setPotionContents(potionContents);
            this.level().addFreshEntity(cloud);
        }

        private void applyWater(Vec3 center) {
            AABB bounds = new AABB(
                    center.x - this.effectRadius,
                    center.y - 2.0,
                    center.z - this.effectRadius,
                    center.x + this.effectRadius,
                    center.y + 2.0,
                    center.z + this.effectRadius
            );
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, bounds)) {
                if (living.distanceToSqr(center.x, center.y, center.z) < (double)(this.effectRadius * this.effectRadius)) {
                    if (living.isSensitiveToWater()) {
                        living.hurt(this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
                    }
                    if (living.isOnFire() && living.isAlive()) {
                        living.extinguishFire();
                    }
                }
            }

            for (Axolotl axolotl : this.level().getEntitiesOfClass(Axolotl.class, bounds)) {
                axolotl.rehydrate();
            }
        }
    }
}
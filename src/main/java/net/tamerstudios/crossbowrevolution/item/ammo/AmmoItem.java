package net.tamerstudios.crossbowrevolution.item.ammo;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AmmoItem extends ArrowItem {
    public static final float ARROW_DAMAGE = 2.0F;
    public static final float BOLT_DAMAGE = 2.2F;
    public static final float IRON_DAMAGE_MULTIPLIER = 1.2F;

    private final float baseDamage;
    private final boolean bolt;
    private final float armorPenetration;
    private final boolean explosive;

    public AmmoItem(Properties properties, float baseDamage, boolean bolt, float armorPenetration) {
        this(properties, baseDamage, bolt, armorPenetration, false);
    }

    public AmmoItem(Properties properties, float baseDamage, boolean bolt, float armorPenetration, boolean explosive) {
        super(properties);
        this.baseDamage = baseDamage;
        this.bolt = bolt;
        this.armorPenetration = armorPenetration;
        this.explosive = explosive;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammunition, LivingEntity owner, ItemStack firedFromWeapon) {
        return new AmmoProjectile(level, owner, ammunition, firedFromWeapon, this.baseDamage, this.bolt, this.armorPenetration, this.explosive);
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        AmmoProjectile arrow = new AmmoProjectile(
                level,
                position.x(),
                position.y(),
                position.z(),
                stack.copyWithCount(1),
                this.baseDamage,
                this.bolt,
                this.armorPenetration,
                this.explosive
        );
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
}
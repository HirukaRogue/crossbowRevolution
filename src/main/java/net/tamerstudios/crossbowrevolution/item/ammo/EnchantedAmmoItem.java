package net.tamerstudios.crossbowrevolution.item.ammo;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tamerstudios.crossbowrevolution.tags.CrossbowRevolutionTags;

public class EnchantedAmmoItem extends ArrowItem {
    private static final int ENCHANTABILITY = 10;

    public EnchantedAmmoItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTABILITY;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammunition, LivingEntity owner, ItemStack firedFromWeapon) {
        boolean bolt = ammunition.is(CrossbowRevolutionTags.Items.BOLTS);
        AbstractArrow arrow = new AmmoProjectile(
                level,
                owner,
                ammunition,
                firedFromWeapon,
                bolt ? AmmoItem.BOLT_DAMAGE : AmmoItem.ARROW_DAMAGE,
                bolt,
                0.0F
        );
        applyCustomEnchantments(ammunition, arrow);
        return arrow;
    }

    protected void applyCustomEnchantments(ItemStack ammunition, AbstractArrow arrow) {
        // Add custom enchantment effects here.
    }
}
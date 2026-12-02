package net.tamerstudios.crossbowrevolution.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.animation.CrossbowAnimationHandler;
import net.tamerstudios.crossbowrevolution.tags.CrossbowRevolutionTags;

public final class CrossbowItemModelProperties {
    private static final ResourceLocation PULLING = ResourceLocation.fromNamespaceAndPath("minecraft", "pulling");
    private static final ResourceLocation PULL = ResourceLocation.fromNamespaceAndPath("minecraft", "pull");
    private static final ResourceLocation CHARGED = ResourceLocation.fromNamespaceAndPath("minecraft", "charged");
    private static final ResourceLocation FIREWORK = ResourceLocation.fromNamespaceAndPath("minecraft", "firework");
    private static final ResourceLocation AMMO_TYPE = ResourceLocation.fromNamespaceAndPath(CrossbowRevolutionMain.MOD_ID, "ammo_type");

    private CrossbowItemModelProperties() {
    }

    public static void register(Item item) {
        ItemProperties.register(item, PULLING, (stack, level, entity, seed) -> isPulling(stack, entity) ? 1.0F : 0.0F);
        ItemProperties.register(item, PULL, (stack, level, entity, seed) -> {
            if (!isPulling(stack, entity)) {
                return 0.0F;
            }
            return CrossbowAnimationHandler.getState(stack, entity, 0.0F).progress();
        });
        ItemProperties.register(item, CHARGED, (stack, level, entity, seed) -> chargedProjectiles(stack).isEmpty() ? 0.0F : 1.0F);
        ItemProperties.register(item, FIREWORK, (stack, level, entity, seed) -> chargedProjectiles(stack).getItems().stream()
                .anyMatch(projectile -> projectile.is(Items.FIREWORK_ROCKET)) ? 1.0F : 0.0F);
        ItemProperties.register(item, AMMO_TYPE, (stack, level, entity, seed) -> {
            if (chargedProjectiles(stack).isEmpty()) {
                return 0.0F;
            }
            AmmoType ammoType = AmmoType.from(chargedProjectiles(stack).getItems().getFirst());
            return ammoType == null ? 0.0F : ammoType.propertyValue();
        });
    }

    private static boolean isPulling(ItemStack stack, LivingEntity entity) {
        return entity != null && entity.isUsingItem() && entity.getUseItem().getItem() == stack.getItem();
    }

    private static ChargedProjectiles chargedProjectiles(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
    }

    public enum AmmoType {
        ARROW("arrow", "arrow", 1),
        BOLT("bolt", "bolt", 2),
        IRON_ARROW("iron_arrow", "arrow", 3),
        IRON_BOLT("iron_bolt", "bolt", 4),
        BOMB_ARROW("bomb_arrow", "arrow", 5),
        BOMB_BOLT("bomb_bolt", "bolt", 6),
        DIAMOND_ARROW("diamond_arrow", "arrow", 7),
        DIAMOND_BOLT("diamond_bolt", "bolt", 8),
        ENCHANTED_ARROW("enchanted_arrow", "arrow", 9),
        ENCHANTED_BOLT("enchanted_bolt", "bolt", 10),
        POTION_ARROW("potion_arrow", "arrow", 11),
        POTION_BOLT("potion_bolt", "bolt", 12);

        private final String textureName;
        private final String projectileType;
        private final float propertyValue;

        AmmoType(String textureName, String projectileType, float propertyValue) {
            this.textureName = textureName;
            this.projectileType = projectileType;
            this.propertyValue = propertyValue;
        }

        public String textureName() {
            return textureName;
        }

        public String projectileType() {
            return projectileType;
        }

        public float propertyValue() {
            return propertyValue;
        }

        public boolean isPotion() {
            return this == POTION_ARROW || this == POTION_BOLT;
        }

        public static AmmoType from(ItemStack projectile) {
            String itemName = BuiltInRegistries.ITEM.getKey(projectile.getItem()).getPath();
            boolean bolt = projectile.is(CrossbowRevolutionTags.Items.BOLTS) || itemName.endsWith("_bolt");

            if (itemName.contains("bomb")) {
                return bolt ? BOMB_BOLT : BOMB_ARROW;
            }
            if (itemName.contains("diamond")) {
                return bolt ? DIAMOND_BOLT : DIAMOND_ARROW;
            }
            if (itemName.contains("enchanted")) {
                return bolt ? ENCHANTED_BOLT : ENCHANTED_ARROW;
            }
            if (itemName.contains("potion") || projectile.has(DataComponents.POTION_CONTENTS)) {
                return bolt ? POTION_BOLT : POTION_ARROW;
            }
            if (itemName.contains("iron")) {
                return bolt ? IRON_BOLT : IRON_ARROW;
            }

            if (bolt) {
                return BOLT;
            }
            return itemName.contains("arrow") ? ARROW : null;
        }
    }
}
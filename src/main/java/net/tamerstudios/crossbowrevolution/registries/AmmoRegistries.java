package net.tamerstudios.crossbowrevolution.registries;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.item.ammo.AmmoItem;
import net.tamerstudios.crossbowrevolution.item.ammo.EnchantedAmmoItem;
import net.tamerstudios.crossbowrevolution.item.ammo.PotionAmmoItem;

public class AmmoRegistries {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CrossbowRevolutionMain.MOD_ID);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    //
    // Ammo registries
    //

    //== Bolts ==

    //Normal bolt
    public static final DeferredItem<AmmoItem> BOLT =
            ITEMS.register("bolt",
                    properties -> new AmmoItem(new Item.Properties(), AmmoItem.BOLT_DAMAGE, true, 0.0F));

    //Iron bolt
    public static final DeferredItem<AmmoItem> IRON_BOLT =
            ITEMS.register("bolt_iron",
                    properties -> new AmmoItem(new Item.Properties(), AmmoItem.BOLT_DAMAGE * AmmoItem.IRON_DAMAGE_MULTIPLIER, true, 0.0F));

    //Diamond bolt
    public static final DeferredItem<AmmoItem> DIAMOND_BOLT =
            ITEMS.register("bolt_diamond",
                    properties -> new AmmoItem(new Item.Properties(), AmmoItem.BOLT_DAMAGE, true, 0.4F));

    //Enchanted bolt
    public static final DeferredItem<EnchantedAmmoItem> ENCHANTED_BOLT =
            ITEMS.register("bolt_enchanted",
                    properties -> new EnchantedAmmoItem(
                            new Item.Properties()
                    ));

    //Bomb bolt
    public static final DeferredItem<AmmoItem> BOMB_BOLT =
            ITEMS.register("bolt_bomb",
                    properties -> new AmmoItem(new Item.Properties(), 0.0F, true, 0.0F, true));

    //Potion bolt
    public static final DeferredItem<PotionAmmoItem> POTION_BOLT =
            ITEMS.register("bolt_potion",
                    properties -> new PotionAmmoItem(
                            new Item.Properties(), true
                    ));

    //== Arrows

    //Iron arrow
    public static final DeferredItem<AmmoItem> IRON_ARROW =
            ITEMS.register("arrow_iron",
                    properties -> new AmmoItem(new Item.Properties(), AmmoItem.ARROW_DAMAGE * AmmoItem.IRON_DAMAGE_MULTIPLIER, false, 0.0F));

    //Diamond arrow
    public static final DeferredItem<AmmoItem> DIAMOND_ARROW =
            ITEMS.register("arrow_diamond",
                    properties -> new AmmoItem(new Item.Properties(), AmmoItem.ARROW_DAMAGE, false, 0.2F));

    //Enchanted arrow
    public static final DeferredItem<EnchantedAmmoItem> ENCHANTED_ARROW =
            ITEMS.register("arrow_enchanted",
                    properties -> new EnchantedAmmoItem(
                            new Item.Properties()
                    ));

    //Bomb arrow
    public static final DeferredItem<AmmoItem> BOMB_ARROW =
            ITEMS.register("arrow_bomb",
                    properties -> new AmmoItem(new Item.Properties(), 0.0F, false, 0.0F, true));

    //Potion arrow
    public static final DeferredItem<PotionAmmoItem> POTION_ARROW =
            ITEMS.register("arrow_potion",
                    properties -> new PotionAmmoItem(
                            new Item.Properties(), false
                    ));
}

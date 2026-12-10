
package net.tamerstudios.crossbowrevolution.registries;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.item.crossbows.NormalCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.CranequinCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.SemiAutoCrossbow;

public final class CrossbowItemRegistries {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CrossbowRevolutionMain.MOD_ID);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    //
    // Crossbow registries
    //

    //== Normal Crossbows ==

    //hand crossbow
    public static final DeferredItem<NormalCrossbow> HAND_CROSSBOW =
            ITEMS.register("hand_crossbow",
                    properties -> new NormalCrossbow(
                            new Item.Properties().durability(400),
                            0.5F,
                            7,
                            0.5F,
                            NormalCrossbow.FirstPersonHoldStyle.ONE_HANDED
                    ));

    //heavy crossbow
    public static final DeferredItem<NormalCrossbow> HEAVY_CROSSBOW =
            ITEMS.register("heavy_crossbow",
                    properties -> new NormalCrossbow(
                            new Item.Properties().durability(800),
                            3.0F,
                            9,
                            2.0F,
                            NormalCrossbow.FirstPersonHoldStyle.TWO_HANDED
                    ));

    //== cranequin Crossbows

    //cranequin crossbow
    public static final DeferredItem<CranequinCrossbow> NORMAL_CRANEQUIN =
            ITEMS.register("cranequin_crossbow",
                    properties -> new CranequinCrossbow(
                            new Item.Properties().durability(900),
                            5.5F,
                            12,
                            1.5F
                    ));

    //heavy cranequin crossbow
    public static final DeferredItem<CranequinCrossbow> HEAVY_CRANEQUIN =
            ITEMS.register("heavy_cranequin_crossbow",
                    properties -> new CranequinCrossbow(
                            new Item.Properties().durability(1200),
                            8.0F,
                            15,
                            2.0F
                    ));

    //== Special Crossbows ==

    //semi-auto crossbow
    public static final DeferredItem<SemiAutoCrossbow> SEMI_AUTO_CROSSBOW =
            ITEMS.register("semi-auto_crossbow",
                    properties -> new SemiAutoCrossbow(
                            new Item.Properties().durability(600),
                            1.0F,
                            7,
                            0.5F,
                            3
                    ));


}
package net.tamerstudios.crossbowrevolution.datagen.itemdata;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider.PotionBaseTexture;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemModelProvider.PotionAmmoModelType;
import net.tamerstudios.crossbowrevolution.datagen.itemdata.providers.CrossbowRevolutionItemTagProvider;
import net.tamerstudios.crossbowrevolution.miscelaneous.tagdata.TagForItems;

import java.util.ArrayList;
import java.util.List;

public class ItemDataBuilder {
    private final Item item;
    private boolean hasModel = false;

    private final List<Runnable> buildActions = new ArrayList<>();

    private ItemDataBuilder(Item item) {
        this.item = item;
    }

    public static ItemDataBuilder item(Item item) {
        return new ItemDataBuilder(item);
    }

    public ItemDataBuilder basicItem() {
        if (!hasModel) {
            buildActions.add(() -> CrossbowRevolutionItemModelProvider.BASIC_ITEM.add(() -> this.item));
            hasModel = true;
            return this;
        }

        throw new IllegalArgumentException("An item cannot have more than 1 item model, item: " + this.item);
    }

    public ItemDataBuilder potionAmmoItem(PotionAmmoModelType type) {
        if (!hasModel) {
            buildActions.add(() -> CrossbowRevolutionItemModelProvider.POTION_AMMO_ITEM.add(
                    () -> new CrossbowRevolutionItemModelProvider.PotionAmmoItemData(() -> this.item, type)
            ));
            hasModel = true;
            return this;
        }

        throw new IllegalArgumentException("An item cannot have more than 1 item model, item: " + this.item);
    }

    public ItemDataBuilder normalCrossbowItem(int pullingFrames, PotionBaseTexture potionBaseTexture) {
        if (!hasModel) {
            buildActions.add(() -> CrossbowRevolutionItemModelProvider.NORMAL_CROSSBOW_ITEM.add(
                    () -> new CrossbowRevolutionItemModelProvider.CrossbowItemData(
                            () -> this.item,
                            pullingFrames,
                            potionBaseTexture
                    )
            ));
            hasModel = true;
            return this;
        }

        throw new IllegalArgumentException("An item cannot have more than 1 item model, item: " + this.item);
    }

    public ItemDataBuilder cranequinCrossbowItem(int pullingFrames, PotionBaseTexture potionBaseTexture) {
        if (!hasModel) {
            buildActions.add(() -> CrossbowRevolutionItemModelProvider.CRANEQUIN_CROSSBOW_ITEM.add(
                    () -> new CrossbowRevolutionItemModelProvider.CrossbowItemData(
                            () -> this.item,
                            pullingFrames,
                            potionBaseTexture
                    )
            ));
            hasModel = true;
            return this;
        }

        throw new IllegalArgumentException("An item cannot have more than 1 item model, item: " + this.item);
    }

    public ItemDataBuilder semiAutoCrossbowItem(int rearmFrames, PotionBaseTexture potionBaseTexture) {
        if (!hasModel) {
            buildActions.add(() -> CrossbowRevolutionItemModelProvider.SEMI_AUTO_CROSSBOW_ITEM.add(
                    () -> new CrossbowRevolutionItemModelProvider.CrossbowItemData(
                            () -> this.item,
                            rearmFrames,
                            potionBaseTexture
                    )
            ));
            hasModel = true;
            return this;
        }

        throw new IllegalArgumentException("An item cannot have more than 1 item model, item: " + this.item);
    }

    public ItemDataBuilder addToTag(TagKey<Item> tagKey) {
        buildActions.add(() -> CrossbowRevolutionItemTagProvider.BRAIN.add(() -> new TagForItems(this.item, tagKey)));
        return this;
    }

    public void build() {
        for (Runnable action : buildActions) {
            action.run();
        }

        buildActions.clear();
    }
}

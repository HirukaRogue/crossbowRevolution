package net.tamerstudios.crossbowrevolution.datagen.itemdata.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tamerstudios.crossbowrevolution.CrossbowRevolutionMain;
import net.tamerstudios.crossbowrevolution.client.CrossbowItemModelProperties;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class CrossbowRevolutionItemModelProvider extends ItemModelProvider {
    public static final List<Supplier<Item>> BASIC_ITEM = new ArrayList<>();
    public static final List<Supplier<CrossbowItemData>> NORMAL_CROSSBOW_ITEM = new ArrayList<>();
    public static final List<Supplier<CrossbowItemData>> CRANEQUIN_CROSSBOW_ITEM = new ArrayList<>();

    private static final ResourceLocation PULLING = ResourceLocation.fromNamespaceAndPath("minecraft", "pulling");
    private static final ResourceLocation PULL = ResourceLocation.fromNamespaceAndPath("minecraft", "pull");
    private static final ResourceLocation CHARGED = ResourceLocation.fromNamespaceAndPath("minecraft", "charged");
    private static final ResourceLocation FIREWORK = ResourceLocation.fromNamespaceAndPath("minecraft", "firework");
    private static final ResourceLocation AMMO_TYPE = ResourceLocation.fromNamespaceAndPath(CrossbowRevolutionMain.MOD_ID, "ammo_type");
    private static final int PULLING_ANIMATION_FRAME_TIME = 2;
    private static final int PULLING_ANIMATION_FRAME_COUNT = 8;

    private final List<Path> animatedTextureMetadata = new ArrayList<>();

    public enum PotionBaseTexture {
        GLOBAL,
        ITEM_SPECIFIC
    }

    public record CrossbowItemData(Supplier<Item> item, int pullingFrames, PotionBaseTexture potionBaseTexture) {
    }

    public CrossbowRevolutionItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, CrossbowRevolutionMain.MOD_ID, existingFileHelper);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        this.animatedTextureMetadata.clear();
        CompletableFuture<?> modelOutput = super.run(cache);

        JsonObject animation = new JsonObject();
        animation.addProperty("frametime", PULLING_ANIMATION_FRAME_TIME);
        animation.addProperty("width", 16);
        animation.addProperty("height", 16);

        JsonArray frames = new JsonArray();
        for (int frame = 0; frame < PULLING_ANIMATION_FRAME_COUNT; frame++) {
            frames.add(frame);
        }
        animation.add("frames", frames);

        JsonObject metadata = new JsonObject();
        metadata.add("animation", animation);

        CompletableFuture<?>[] metadataOutputs = this.animatedTextureMetadata.stream()
                .map(path -> DataProvider.saveStable(cache, metadata, path))
                .toArray(CompletableFuture<?>[]::new);

        return CompletableFuture.allOf(modelOutput, CompletableFuture.allOf(metadataOutputs));
    }

    @Override
    protected void registerModels() {
        if (!BASIC_ITEM.isEmpty()) {
            for (Supplier<Item> supplier : BASIC_ITEM) {
                this.basicItem(supplier.get());
            }
        }

        for (Supplier<CrossbowItemData> supplier : NORMAL_CROSSBOW_ITEM) {
            CrossbowItemData data = supplier.get();
            this.normalCrossbowItem(data.item().get(), data.pullingFrames(), data.potionBaseTexture());
        }

        for (Supplier<CrossbowItemData> supplier : CRANEQUIN_CROSSBOW_ITEM) {
            CrossbowItemData data = supplier.get();
            this.cranequinCrossbowItem(data.item().get(), data.pullingFrames(), data.potionBaseTexture());
        }
    }

    private void normalCrossbowItem(Item item, int pullingFrames, PotionBaseTexture potionBaseTexture) {
        if (pullingFrames < 1) {
            throw new IllegalArgumentException("A crossbow must have at least one pulling frame");
        }

        Objects.requireNonNull(potionBaseTexture, "potionBaseTexture");

        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        String texturePrefix = itemName.endsWith("_standby")
                ? itemName.substring(0, itemName.length() - "_standby".length())
                : itemName;

        ItemModelBuilder model = this.getBuilder(itemName)
                .parent(this.getExistingFile(mcLoc("item/crossbow")))
                .texture("layer0", modLoc("item/" + texturePrefix + "_standby"));

        for (int frame = 0; frame < pullingFrames; frame++) {
            String frameSuffix = pullingFrames == 1 ? "" : "_" + frame;
            ItemModelBuilder pullingModel = this.getBuilder(texturePrefix + "_pulling" + frameSuffix)
                    .parent(this.getExistingFile(mcLoc("item/crossbow")))
                    .texture("layer0", modLoc("item/" + texturePrefix + "_pulling" + frameSuffix));

            ItemModelBuilder.OverrideBuilder pullingOverride = model.override()
                    .predicate(PULLING, 1.0F);
            if (frame > 0) {
                pullingOverride.predicate(PULL, (float) frame / pullingFrames);
            }
            pullingOverride.model(pullingModel).end();
        }

        for (CrossbowItemModelProperties.AmmoType ammoType : CrossbowItemModelProperties.AmmoType.values()) {
            String modelName = texturePrefix + "_" + ammoType.textureName();
            ItemModelBuilder ammoModel = this.getBuilder(modelName)
                    .parent(this.getExistingFile(mcLoc("item/crossbow")));

            if (ammoType.isPotion()) {
                String basePrefix = potionBaseTexture == PotionBaseTexture.GLOBAL
                        ? "global_crossbow"
                        : texturePrefix;
                ammoModel.texture("layer0", modLoc("item/" + basePrefix + "_potion_" + ammoType.projectileType() + "_base"))
                        .texture("layer1", modLoc("item/" + texturePrefix + "_" + ammoType.textureName()));
            } else {
                ammoModel.texture("layer0", modLoc("item/" + texturePrefix + "_" + ammoType.textureName()));
            }

            model.override()
                    .predicate(CHARGED, 1.0F)
                    .predicate(AMMO_TYPE, ammoType.propertyValue())
                    .model(ammoModel)
                    .end();
        }

        ItemModelBuilder fireworkModel = this.getBuilder(texturePrefix + "_firework")
                .parent(this.getExistingFile(mcLoc("item/crossbow")))
                .texture("layer0", modLoc("item/" + texturePrefix + "_firework"));
        model.override()
                .predicate(CHARGED, 1.0F)
                .predicate(FIREWORK, 1.0F)
                .model(fireworkModel)
                .end();
    }

    private void cranequinCrossbowItem(Item item, int pullingFrames, PotionBaseTexture potionBaseTexture) {
        if (pullingFrames < 1) {
            throw new IllegalArgumentException("A cranequin crossbow must have at least one pulling frame");
        }

        Objects.requireNonNull(potionBaseTexture, "potionBaseTexture");

        String itemName = BuiltInRegistries.ITEM.getKey(item).getPath();
        String texturePrefix = itemName.endsWith("_standby")
                ? itemName.substring(0, itemName.length() - "_standby".length())
                : itemName;

        ItemModelBuilder model = this.getBuilder(itemName)
                .parent(this.getExistingFile(mcLoc("item/crossbow")))
                .texture("layer0", modLoc("item/" + texturePrefix + "_standby"));

        for (int frame = 0; frame < pullingFrames; frame++) {
            String frameSuffix = pullingFrames == 1 ? "" : "_" + frame;
            ItemModelBuilder pullingModel = this.getBuilder(texturePrefix + "_pulling" + frameSuffix)
                    .parent(this.getExistingFile(mcLoc("item/crossbow")))
                    .texture("layer0", modLoc("item/" + texturePrefix + "_pulling" + frameSuffix));

            ItemModelBuilder.OverrideBuilder pullingOverride = model.override()
                    .predicate(PULLING, 1.0F);
            if (frame > 0) {
                pullingOverride.predicate(PULL, (float) frame / pullingFrames);
            }
            pullingOverride.model(pullingModel).end();

            if (frame < pullingFrames - 1) {
                this.animatedTextureMetadata.add(this.output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                        .resolve(CrossbowRevolutionMain.MOD_ID)
                        .resolve("textures/item/" + texturePrefix + "_pulling" + frameSuffix + ".png.mcmeta"));
            }
        }

        for (CrossbowItemModelProperties.AmmoType ammoType : CrossbowItemModelProperties.AmmoType.values()) {
            String modelName = texturePrefix + "_" + ammoType.textureName();
            ItemModelBuilder ammoModel = this.getBuilder(modelName)
                    .parent(this.getExistingFile(mcLoc("item/crossbow")));

            if (ammoType.isPotion()) {
                String basePrefix = potionBaseTexture == PotionBaseTexture.GLOBAL
                        ? "global_crossbow"
                        : texturePrefix;
                ammoModel.texture("layer0", modLoc("item/" + basePrefix + "_potion_" + ammoType.projectileType() + "_base"))
                        .texture("layer1", modLoc("item/" + texturePrefix + "_" + ammoType.textureName()));
            } else {
                ammoModel.texture("layer0", modLoc("item/" + texturePrefix + "_" + ammoType.textureName()));
            }

            model.override()
                    .predicate(CHARGED, 1.0F)
                    .predicate(AMMO_TYPE, ammoType.propertyValue())
                    .model(ammoModel)
                    .end();
        }

        ItemModelBuilder fireworkModel = this.getBuilder(texturePrefix + "_firework")
                .parent(this.getExistingFile(mcLoc("item/crossbow")))
                .texture("layer0", modLoc("item/" + texturePrefix + "_firework"));
        model.override()
                .predicate(CHARGED, 1.0F)
                .predicate(FIREWORK, 1.0F)
                .model(fireworkModel)
                .end();
    }
}

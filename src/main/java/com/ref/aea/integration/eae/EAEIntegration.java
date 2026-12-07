package com.ref.aea.integration.eae;

import appeng.core.definitions.AEItems;
import appeng.items.parts.PartItem;
import appeng.recipes.transform.TransformCircumstance;
import com.glodblock.github.extendedae.common.EPPItemAndBlock;
import com.ref.aea.core.definitions.AEABlockEntityType;
import com.ref.aea.core.definitions.AEABlocks;
import com.ref.aea.core.definitions.AEAItems;
import com.ref.aea.data.AEABlockTagsProvider;
import com.ref.aea.data.AEAItemTagsProvider;
import com.ref.aea.data.AEARecipeProvider;
import com.ref.aea.integration.eae.mirror.MirrorEXPatternProviderBlock;
import com.ref.aea.integration.eae.mirror.MirrorEXPatternProviderBlockEntity;
import com.ref.aea.integration.eae.mirror.MirrorEXPatternProviderPart;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

public class EAEIntegration {

  public static RegistryObject<MirrorEXPatternProviderBlock> MIRROR_EX_PATTERN_PROVIDER_BLOCK;
  public static RegistryObject<BlockEntityType<MirrorEXPatternProviderBlockEntity>>
      MIRROR_EX_PATTERN_PROVIDER_BE;
  public static RegistryObject<PartItem<MirrorEXPatternProviderPart>>
      MIRROR_EX_PATTERN_PROVIDER_PART;

  public static void init() {
    MIRROR_EX_PATTERN_PROVIDER_BLOCK =
        AEABlocks.block(
            "mirror_ex_pattern_provider",
            "ME Mirror Extended Pattern Provider",
            MirrorEXPatternProviderBlock::new);

    MIRROR_EX_PATTERN_PROVIDER_BE =
        AEABlockEntityType.create(
            "mirror_ex_pattern_provider",
            MirrorEXPatternProviderBlockEntity.class,
            MirrorEXPatternProviderBlockEntity::new,
            MIRROR_EX_PATTERN_PROVIDER_BLOCK);

    MIRROR_EX_PATTERN_PROVIDER_PART =
        AEAItems.createPart(
            "mirror_ex_pattern_provider_part",
            "ME Mirror Extended Pattern Provider",
            new Item.Properties(),
            MirrorEXPatternProviderPart.class,
            MirrorEXPatternProviderPart::new);

    AEABlockTagsProvider.BLOCK_OPTIONAL_MAP.put(
        BlockTags.MINEABLE_WITH_PICKAXE, MIRROR_EX_PATTERN_PROVIDER_BLOCK.getKey().location());

    AEAItemTagsProvider.ITEM_OPTIONAL_MAP.putAll(
        AEAItemTagsProvider.MIRROR_PATTERN_PROVIDER,
        List.of(
            MIRROR_EX_PATTERN_PROVIDER_BLOCK.getKey().location(),
            MIRROR_EX_PATTERN_PROVIDER_PART.getKey().location()));

    AEARecipeProvider.addMutualConversionRecipes(
        MIRROR_EX_PATTERN_PROVIDER_BLOCK,
        MIRROR_EX_PATTERN_PROVIDER_PART,
        "expatternprovider",
        TransformCircumstance.fluid(FluidTags.WATER),
        AEARecipeProvider.i(EPPItemAndBlock.EX_PATTERN_PROVIDER),
        AEARecipeProvider.i(AEItems.SINGULARITY));

    DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> EAEIntegrationClient::init);
  }

  public static void forEachMirrorProvider(BiConsumer<ItemLike, String> consumer) {
    String group = MIRROR_EX_PATTERN_PROVIDER_BLOCK.get().getDescriptionId();
    consumer.accept(MIRROR_EX_PATTERN_PROVIDER_BLOCK.get(), group);
    consumer.accept(MIRROR_EX_PATTERN_PROVIDER_PART.get(), group);
  }
}

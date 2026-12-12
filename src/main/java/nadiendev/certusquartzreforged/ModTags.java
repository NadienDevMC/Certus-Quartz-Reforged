package nadiendev.certusquartzreforged;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final TagKey<Block> CERTUS_QUARTZ_ORE_BLOCKS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores/certus_quartz"));
    public static final TagKey<Item> CERTUS_QUARTZ_ORE_ITEMS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ores/certus_quartz"));
    public static final TagKey<Item> CERTUS_ORES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(CertusQuartzReforged.MODID, "certus_ores"));

    private ModTags() {
    }
}

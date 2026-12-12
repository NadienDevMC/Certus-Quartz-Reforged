package nadiendev.certusquartzreforged.datagen.providers;

import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, CertusQuartzReforged.MODID);
    }

    @SafeVarargs
    private static ResourceKey<Block>[] keys(ResourceKey<Block>... keys) {
        return keys;
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        ResourceKey<Block>[] ores = keys(
                ModBlocks.CERTUS_QUARTZ_ORE.key(),
                ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.key(),
                ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.key(),
                ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.key()
        );
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ores);
        tag(BlockTags.NEEDS_IRON_TOOL).add(ores);
        tag(ModTags.CERTUS_QUARTZ_ORE_BLOCKS).add(ores);
        tag(Tags.BlockItems.ORES.block()).addTag(ModTags.CERTUS_QUARTZ_ORE_BLOCKS);
    }
}

package nadiendev.certusquartzreforged.datagen.providers;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.data.DataGenerator;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraft.data.tags.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(DataGenerator generator, ExistingFileHelper files) {
        super(generator, CertusQuartzReforged.MODID, files);
    }

    @Override
    protected void addTags() {
        Block[] ores = {
                ModBlocks.CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get(),
                ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get()
        };
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ores);
        tag(BlockTags.NEEDS_IRON_TOOL).add(ores);
        tag(ModTags.CERTUS_QUARTZ_ORE_BLOCKS).add(ores);
        tag(Tags.Blocks.ORES).addTag(ModTags.CERTUS_QUARTZ_ORE_BLOCKS);
    }
}

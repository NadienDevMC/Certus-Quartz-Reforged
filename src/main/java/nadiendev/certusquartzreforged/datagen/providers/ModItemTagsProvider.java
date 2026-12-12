package nadiendev.certusquartzreforged.datagen.providers;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, registries, blockTags, CertusQuartzReforged.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        copy(ModTags.CERTUS_QUARTZ_ORE_BLOCKS, ModTags.CERTUS_QUARTZ_ORE_ITEMS);
        copy(Tags.Blocks.ORES, Tags.Items.ORES);

        ModItems.ITEMS.getEntries().forEach(item -> tag(ModTags.CERTUS_ORES).add(item.get()));
        // Menas de AE2 Crystal Science, solo si esta instalado
        for (String name : List.of("certus_quartz_ore", "deepslate_certus_quartz_ore",
                "charged_certus_quartz_ore", "deepslate_charged_certus_quartz_ore")) {
            tag(ModTags.CERTUS_ORES).addOptional(ResourceLocation.fromNamespaceAndPath("ae2cs", name));
        }
    }
}

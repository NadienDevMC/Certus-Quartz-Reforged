package nadiendev.certusquartzreforged.datagen.providers;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagCopyingItemTagProvider;

public class ModItemTagsProvider extends BlockTagCopyingItemTagProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            CompletableFuture<TagsProvider.TagLookup<Block>> blockTags) {
        super(output, registries, blockTags, CertusQuartzReforged.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        copy(ModTags.CERTUS_QUARTZ_ORE_BLOCKS, ModTags.CERTUS_QUARTZ_ORE_ITEMS);
        copy(Tags.Blocks.ORES, Tags.Items.ORES);

        ModItems.ITEMS.getEntries().forEach(item -> tag(ModTags.CERTUS_ORES).add(item.getKey()));
        // Menas de AE2 Crystal Science, solo si esta instalado
        for (String name : List.of("certus_quartz_ore", "deepslate_certus_quartz_ore",
                "charged_certus_quartz_ore", "deepslate_charged_certus_quartz_ore")) {
            getOrCreateRawBuilder(ModTags.CERTUS_ORES)
                    .addOptionalElement(Identifier.fromNamespaceAndPath("ae2cs", name));
        }
    }
}

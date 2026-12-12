package nadiendev.certusquartzreforged.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockLootProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockStateProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModLanguageProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemModelProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModRecipeProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModWorldGenProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        boolean client = event.includeClient();
        generator.addProvider(client, new ModLanguageProvider(output, "en_us"));
        generator.addProvider(client, new ModLanguageProvider(output, "es_es"));
        // Los modelos de bloque deben generarse antes que los de item, que los usan como padre
        generator.addProvider(client, new ModBlockStateProvider(output, files));
        generator.addProvider(client, new ModItemModelProvider(output, files));

        boolean server = event.includeServer();
        generator.addProvider(server, new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK)),
                registries));
        ModBlockTagsProvider blockTags = generator.addProvider(server,
                new ModBlockTagsProvider(output, registries, files));
        generator.addProvider(server, new ModItemTagsProvider(output, registries, blockTags.contentsGetter(), files));
        generator.addProvider(server, new ModRecipeProvider(output, registries));
        generator.addProvider(server, new ModWorldGenProvider(output, registries));
    }
}

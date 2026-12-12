package nadiendev.certusquartzreforged.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockLootProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModLanguageProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModModelProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModRecipeProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModWorldGenProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    // El run "data" es el de cliente, que genera tanto los assets como los datos
    public static void gatherData(GatherDataEvent.Client event) {
        PackOutput output = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        event.addProvider(new ModLanguageProvider(output, "en_us"));
        event.addProvider(new ModLanguageProvider(output, "es_es"));
        event.addProvider(new ModModelProvider(output));

        event.addProvider(new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK)),
                registries));
        ModBlockTagsProvider blockTags = event.addProvider(new ModBlockTagsProvider(output, registries));
        event.addProvider(new ModItemTagsProvider(output, registries, blockTags.contentsGetter()));
        event.addProvider(new ModRecipeProvider.Runner(output, registries));
        event.addProvider(new ModWorldGenProvider(output, registries));
    }
}

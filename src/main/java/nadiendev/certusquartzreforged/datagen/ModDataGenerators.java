package nadiendev.certusquartzreforged.datagen;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockLootProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModLanguageProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModModelProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModRecipeProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModWorldGen;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    // Registros de datapack: generación del mundo, botín y recetas
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        ModWorldGen.register(event);
        event.lootTable(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK));
        // Se incluye "mekanism" porque una de las recetas anula una suya
        event.gatherFor(CertusQuartzReforged.MODID, "mekanism").recipe(ModRecipeProvider::new);
    }

    // El run "data" es el de cliente, que genera tanto los assets como los datos
    public static void gatherData(GatherDataEvent.Client event) {
        PackOutput output = event.getGenerator().getPackOutput();

        event.addProvider(new ModLanguageProvider(output, "en_us"));
        event.addProvider(new ModLanguageProvider(output, "es_es"));
        event.addProvider(new ModModelProvider(output));
        event.createBlockAndItemTags(ModBlockTagsProvider::new, ModItemTagsProvider::new);
    }
}

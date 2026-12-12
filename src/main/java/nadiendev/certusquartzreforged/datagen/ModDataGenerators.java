package nadiendev.certusquartzreforged.datagen;

import nadiendev.certusquartzreforged.datagen.providers.ModBlockLootProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockStateProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModBlockTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemModelProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModItemTagsProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModLanguageProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModRecipeProvider;
import nadiendev.certusquartzreforged.datagen.providers.ModWorldGenProvider;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper files = event.getExistingFileHelper();

        boolean client = event.includeClient();
        generator.addProvider(client, new ModLanguageProvider(generator, "en_us"));
        generator.addProvider(client, new ModLanguageProvider(generator, "es_es"));
        // Los modelos de bloque deben generarse antes que los de item, que los usan como padre
        generator.addProvider(client, new ModBlockStateProvider(generator, files));
        generator.addProvider(client, new ModItemModelProvider(generator, files));

        boolean server = event.includeServer();
        generator.addProvider(server, new ModBlockLootProvider(generator));
        ModBlockTagsProvider blockTags = new ModBlockTagsProvider(generator, files);
        generator.addProvider(server, blockTags);
        generator.addProvider(server, new ModItemTagsProvider(generator, blockTags, files));
        generator.addProvider(server, new ModRecipeProvider(generator));
        ModWorldGenProvider.addProviders(generator, files, server);
    }
}

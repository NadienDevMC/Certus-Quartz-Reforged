package nadiendev.certusquartzreforged.datagen.providers;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Map;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import nadiendev.certusquartzreforged.worldgen.OresBiomeModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.JsonCodecProvider;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Generación de mundo: configured features, placed features y el biome modifier que las añade. */
public final class ModWorldGenProvider {
    private static final ResourceLocation ORE = id("certus_quartz_ore");
    private static final ResourceLocation CHARGED_ORE = id("charged_certus_quartz_ore");

    private ModWorldGenProvider() {
    }

    public static void addProviders(DataGenerator generator, ExistingFileHelper files, boolean run) {
        RegistryAccess registries = RegistryAccess.builtinCopy();
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        Registry<ConfiguredFeature<?, ?>> configured =
                registries.registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
        Registry<PlacedFeature> placed = registries.registryOrThrow(Registry.PLACED_FEATURE_REGISTRY);

        Map<ResourceLocation, ConfiguredFeature<?, ?>> configuredFeatures = Map.of(
                ORE, ore(ModBlocks.CERTUS_QUARTZ_ORE.get(), ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get()),
                CHARGED_ORE, ore(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(),
                        ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get()));
        Map<ResourceLocation, PlacedFeature> placedFeatures = Map.of(
                ORE, placed(reference(configured, Registry.CONFIGURED_FEATURE_REGISTRY, ORE), 24),
                CHARGED_ORE, placed(reference(configured, Registry.CONFIGURED_FEATURE_REGISTRY, CHARGED_ORE), 2));

        // Con AE2 Crystal Science sus menas sustituyen a las propias
        BiomeModifier modifier = new OresBiomeModifier(
                registries.registryOrThrow(Registry.BIOME_REGISTRY).getOrCreateTag(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(reference(placed, Registry.PLACED_FEATURE_REGISTRY, ORE),
                        reference(placed, Registry.PLACED_FEATURE_REGISTRY, CHARGED_ORE)),
                GenerationStep.Decoration.UNDERGROUND_ORES, "ae2cs");

        generator.addProvider(run, JsonCodecProvider.forDatapackRegistry(generator, files,
                CertusQuartzReforged.MODID, ops, Registry.CONFIGURED_FEATURE_REGISTRY, configuredFeatures));
        generator.addProvider(run, JsonCodecProvider.forDatapackRegistry(generator, files,
                CertusQuartzReforged.MODID, ops, Registry.PLACED_FEATURE_REGISTRY, placedFeatures));
        generator.addProvider(run, JsonCodecProvider.forDatapackRegistry(generator, files,
                CertusQuartzReforged.MODID, ops, ForgeRegistries.Keys.BIOME_MODIFIERS,
                Map.of(id("add_certus_quartz_ores"), modifier)));
    }

    private static <T> Holder<T> reference(Registry<T> registry, ResourceKey<Registry<T>> key, ResourceLocation name) {
        return registry.getOrCreateHolderOrThrow(ResourceKey.create(key, name));
    }

    private static ConfiguredFeature<?, ?> ore(Block stoneOre, Block deepslateOre) {
        RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        return new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(stone, stoneOre.defaultBlockState()),
                OreConfiguration.target(deepslate, deepslateOre.defaultBlockState())), 4));
    }

    private static PlacedFeature placed(Holder<ConfiguredFeature<?, ?>> feature, int veinsPerChunk) {
        return new PlacedFeature(feature, List.of(
                CountPlacement.of(veinsPerChunk),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(72)),
                BiomeFilter.biome()));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

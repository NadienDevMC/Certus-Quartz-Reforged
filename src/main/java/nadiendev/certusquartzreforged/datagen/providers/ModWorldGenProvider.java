package nadiendev.certusquartzreforged.datagen.providers;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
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
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModWorldGenProvider extends DatapackBuiltinEntriesProvider {
    private static final ResourceKey<ConfiguredFeature<?, ?>> CONFIGURED_ORE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("certus_quartz_ore"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> CONFIGURED_CHARGED_ORE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("charged_certus_quartz_ore"));
    private static final ResourceKey<PlacedFeature> PLACED_ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("certus_quartz_ore"));
    private static final ResourceKey<PlacedFeature> PLACED_CHARGED_ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("charged_certus_quartz_ore"));
    private static final ResourceKey<BiomeModifier> ADD_ORES =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, id("add_certus_quartz_ores"));

    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, builder(),
                // Con AE2 Crystal Science sus menas sustituyen a las propias
                conditions -> conditions.accept(ADD_ORES, new NotCondition(new ModLoadedCondition("ae2cs"))),
                Set.of(CertusQuartzReforged.MODID));
    }

    private static RegistrySetBuilder builder() {
        return new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, ModWorldGenProvider::configuredFeatures)
                .add(Registries.PLACED_FEATURE, ModWorldGenProvider::placedFeatures)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldGenProvider::biomeModifiers);
    }

    private static void configuredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CONFIGURED_ORE, ore(ModBlocks.CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get()));
        context.register(CONFIGURED_CHARGED_ORE, ore(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get()));
    }

    private static ConfiguredFeature<?, ?> ore(Block stoneOre, Block deepslateOre) {
        RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        return new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(stone, stoneOre.defaultBlockState()),
                OreConfiguration.target(deepslate, deepslateOre.defaultBlockState())), 4));
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        context.register(PLACED_ORE, placed(configured, CONFIGURED_ORE, 24));
        context.register(PLACED_CHARGED_ORE, placed(configured, CONFIGURED_CHARGED_ORE, 2));
    }

    private static PlacedFeature placed(HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<ConfiguredFeature<?, ?>> feature, int veinsPerChunk) {
        return new PlacedFeature(configured.getOrThrow(feature), List.of(
                CountPlacement.of(veinsPerChunk),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(72)),
                BiomeFilter.biome()));
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        context.register(ADD_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placed.getOrThrow(PLACED_ORE), placed.getOrThrow(PLACED_CHARGED_ORE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

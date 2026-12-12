package nadiendev.certusquartzreforged.datagen.providers;

import java.util.List;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Vetas de las menas, su colocación y el modificador de biomas que las añade. */
public final class ModWorldGen {
    private static final ResourceKey<Feature> FEATURE_ORE =
            ResourceKey.create(Registries.FEATURE, id("certus_quartz_ore"));
    private static final ResourceKey<Feature> FEATURE_CHARGED_ORE =
            ResourceKey.create(Registries.FEATURE, id("charged_certus_quartz_ore"));
    private static final ResourceKey<PlacedFeature> PLACED_ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("certus_quartz_ore"));
    private static final ResourceKey<PlacedFeature> PLACED_CHARGED_ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("charged_certus_quartz_ore"));
    private static final ResourceKey<BiomeModifier> ADD_ORES =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, id("add_certus_quartz_ores"));

    private ModWorldGen() {
    }

    public static void register(DatapackRegistryGatherer registries) {
        registries.add(Registries.FEATURE, ModWorldGen::features)
                .add(Registries.PLACED_FEATURE, ModWorldGen::placedFeatures)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldGen::biomeModifiers);
    }

    private static void features(BootstrapContext<Feature> context) {
        context.register(FEATURE_ORE, ore(ModBlocks.CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get()));
        context.register(FEATURE_CHARGED_ORE, ore(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(),
                ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get()));
    }

    private static Feature ore(Block stoneOre, Block deepslateOre) {
        RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        return new OreFeature(List.of(
                BlockReplacement.replace(stone, stoneOre.defaultBlockState()),
                BlockReplacement.replace(deepslate, deepslateOre.defaultBlockState())), 4);
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
        context.register(PLACED_ORE, placed(features, FEATURE_ORE, 24));
        context.register(PLACED_CHARGED_ORE, placed(features, FEATURE_CHARGED_ORE, 2));
    }

    private static PlacedFeature placed(HolderGetter<Feature> features, ResourceKey<Feature> feature,
            int veinsPerChunk) {
        return new PlacedFeature(features.getOrThrow(feature), List.of(
                CountPlacement.of(veinsPerChunk),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(72)),
                BiomeFilter.biome()));
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        // Con AE2 Crystal Science sus menas sustituyen a las propias
        context.register(ADD_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(placed.getOrThrow(PLACED_ORE), placed.getOrThrow(PLACED_CHARGED_ORE)),
                        GenerationStep.Decoration.UNDERGROUND_ORES),
                new NotCondition(new ModLoadedCondition("ae2cs")));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

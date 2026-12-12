package nadiendev.certusquartzreforged.datagen.providers;

import com.google.common.hash.Hashing;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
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
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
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
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.common.crafting.conditions.NotCondition;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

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
            ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, id("add_certus_quartz_ores"));

    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, builder(), Set.of(CertusQuartzReforged.MODID));
    }

    // El proveedor de Forge no escribe condiciones: se añaden al biome modifier antes de guardarlo
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path modifier = Path.of("forge", "biome_modifier", "add_certus_quartz_ores.json");
        return super.run((path, data, hash) -> {
            if (!path.endsWith(modifier)) {
                cache.writeIfNeeded(path, data, hash);
                return;
            }
            JsonObject json = JsonParser.parseString(new String(data, StandardCharsets.UTF_8)).getAsJsonObject();
            // Con AE2 Crystal Science sus menas sustituyen a las propias
            JsonArray conditions = new JsonArray();
            conditions.add(CraftingHelper.serialize(new NotCondition(new ModLoadedCondition("ae2cs"))));
            json.add("forge:conditions", conditions);
            byte[] bytes = new GsonBuilder().setPrettyPrinting().create().toJson(json).getBytes(StandardCharsets.UTF_8);
            cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
        });
    }

    private static RegistrySetBuilder builder() {
        return new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, ModWorldGenProvider::configuredFeatures)
                .add(Registries.PLACED_FEATURE, ModWorldGenProvider::placedFeatures)
                .add(ForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldGenProvider::biomeModifiers);
    }

    private static void configuredFeatures(BootstapContext<ConfiguredFeature<?, ?>> context) {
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

    private static void placedFeatures(BootstapContext<PlacedFeature> context) {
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

    private static void biomeModifiers(BootstapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        context.register(ADD_ORES, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placed.getOrThrow(PLACED_ORE), placed.getOrThrow(PLACED_CHARGED_ORE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

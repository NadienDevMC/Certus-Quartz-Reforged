package nadiendev.certusquartzreforged.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.fml.ModList;

/**
 * Añade las menas a los biomas salvo que esté cargado el mod indicado. Forge 1.19.2 ignora {@code forge:conditions} en los
 * biome modifiers, así que la comprobación va aquí.
 */
public record OresBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features,
        GenerationStep.Decoration step, String unlessModLoaded) implements BiomeModifier {
    public static final Codec<OresBiomeModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(OresBiomeModifier::biomes),
                    PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(OresBiomeModifier::features),
                    GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(OresBiomeModifier::step),
                    Codec.STRING.fieldOf("unless_mod_loaded").forGetter(OresBiomeModifier::unlessModLoaded))
            .apply(instance, OresBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && biomes.contains(biome) && !ModList.get().isLoaded(unlessModLoaded)) {
            features.forEach(feature -> builder.getGenerationSettings().addFeature(step, feature));
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}

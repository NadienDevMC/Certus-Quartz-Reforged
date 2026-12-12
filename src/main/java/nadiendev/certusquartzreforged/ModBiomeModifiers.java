package nadiendev.certusquartzreforged;

import com.mojang.serialization.Codec;
import nadiendev.certusquartzreforged.worldgen.OresBiomeModifier;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBiomeModifiers {
    public static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, CertusQuartzReforged.MODID);

    public static final RegistryObject<Codec<? extends BiomeModifier>> ORES =
            SERIALIZERS.register("ores", () -> OresBiomeModifier.CODEC);

    private ModBiomeModifiers() {
    }
}

package nadiendev.certusquartzreforged;

import nadiendev.certusquartzreforged.block.ChargedOreBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, CertusQuartzReforged.MODID);

    public static final RegistryObject<Block> CERTUS_QUARTZ_ORE = BLOCKS.register("certus_quartz_ore",
            () -> new DropExperienceBlock(stoneProperties(), UniformInt.of(2, 5)));
    public static final RegistryObject<Block> DEEPSLATE_CERTUS_QUARTZ_ORE = BLOCKS.register("deepslate_certus_quartz_ore",
            () -> new DropExperienceBlock(deepslateProperties(), UniformInt.of(2, 5)));
    public static final RegistryObject<Block> CHARGED_CERTUS_QUARTZ_ORE = BLOCKS.register("charged_certus_quartz_ore",
            () -> new ChargedOreBlock(stoneProperties(), UniformInt.of(2, 5)));
    public static final RegistryObject<Block> DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE = BLOCKS.register("deepslate_charged_certus_quartz_ore",
            () -> new ChargedOreBlock(deepslateProperties(), UniformInt.of(2, 5)));

    private ModBlocks() {
    }

    private static BlockBehaviour.Properties stoneProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F);
    }

    private static BlockBehaviour.Properties deepslateProperties() {
        return stoneProperties()
                .mapColor(MapColor.DEEPSLATE)
                .sound(SoundType.DEEPSLATE)
                .strength(4.5F, 3.0F);
    }
}

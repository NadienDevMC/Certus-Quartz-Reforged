package nadiendev.certusquartzreforged;

import nadiendev.certusquartzreforged.block.ChargedOreBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CertusQuartzReforged.MODID);

    public static final DeferredBlock<Block> CERTUS_QUARTZ_ORE = BLOCKS.registerBlock("certus_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), ModBlocks::stoneProperties);
    public static final DeferredBlock<Block> DEEPSLATE_CERTUS_QUARTZ_ORE = BLOCKS.registerBlock("deepslate_certus_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties), ModBlocks::deepslateProperties);
    public static final DeferredBlock<Block> CHARGED_CERTUS_QUARTZ_ORE = BLOCKS.registerBlock("charged_certus_quartz_ore",
            properties -> new ChargedOreBlock(UniformInt.of(2, 5), properties), ModBlocks::stoneProperties);
    public static final DeferredBlock<Block> DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE = BLOCKS.registerBlock("deepslate_charged_certus_quartz_ore",
            properties -> new ChargedOreBlock(UniformInt.of(2, 5), properties), ModBlocks::deepslateProperties);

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

package nadiendev.certusquartzreforged.datagen.providers;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(DataGenerator generator, ExistingFileHelper files) {
        super(generator, CertusQuartzReforged.MODID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        ModBlocks.BLOCKS.getEntries().forEach(entry -> simpleBlock(entry.get()));
    }
}

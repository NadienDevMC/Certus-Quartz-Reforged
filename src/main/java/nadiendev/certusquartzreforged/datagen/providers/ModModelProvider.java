package nadiendev.certusquartzreforged.datagen.providers;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.data.PackOutput;

/** Blockstates, modelos de bloque y modelos de ítem. El ítem de cada mena usa el modelo de su bloque. */
public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, CertusQuartzReforged.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        ModBlocks.BLOCKS.getEntries().forEach(entry -> blockModels.createTrivialCube(entry.get()));
    }
}

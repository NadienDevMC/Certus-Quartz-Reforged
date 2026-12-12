package nadiendev.certusquartzreforged.datagen.providers;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, CertusQuartzReforged.MODID, files);
    }

    @Override
    protected void registerModels() {
        ModItems.ITEMS.getEntries().forEach(item -> {
            String name = item.getId().getPath();
            withExistingParent(name, modLoc("block/" + name));
        });
    }
}

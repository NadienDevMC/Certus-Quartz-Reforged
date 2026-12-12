package nadiendev.certusquartzreforged;

import nadiendev.certusquartzreforged.datagen.ModDataGenerators;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CertusQuartzReforged.MODID)
public class CertusQuartzReforged {
    public static final String MODID = "certusquartzreforged";

    public CertusQuartzReforged(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        modBus.addListener(ModDataGenerators::gatherRegistries);
        modBus.addListener(ModDataGenerators::gatherData);
    }
}

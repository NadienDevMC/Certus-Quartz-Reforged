package nadiendev.certusquartzreforged;

import nadiendev.certusquartzreforged.datagen.ModDataGenerators;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CertusQuartzReforged.MODID)
public class CertusQuartzReforged {
    public static final String MODID = "certusquartzreforged";

    public CertusQuartzReforged(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        modBus.addListener(ModDataGenerators::gatherData);
    }
}

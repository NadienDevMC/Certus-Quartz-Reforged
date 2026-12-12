package nadiendev.certusquartzreforged;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CertusQuartzReforged.MODID);

    public static final DeferredItem<BlockItem> CERTUS_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem(ModBlocks.CERTUS_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CERTUS_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> CHARGED_CERTUS_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE =
            ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE);

    private ModItems() {
    }
}

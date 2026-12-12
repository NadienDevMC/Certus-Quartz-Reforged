package nadiendev.certusquartzreforged;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CertusQuartzReforged.MODID);

    public static final RegistryObject<Item> CERTUS_QUARTZ_ORE = blockItem(ModBlocks.CERTUS_QUARTZ_ORE);
    public static final RegistryObject<Item> DEEPSLATE_CERTUS_QUARTZ_ORE = blockItem(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE);
    public static final RegistryObject<Item> CHARGED_CERTUS_QUARTZ_ORE = blockItem(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE);
    public static final RegistryObject<Item> DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE =
            blockItem(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE);

    private ModItems() {
    }

    private static RegistryObject<Item> blockItem(RegistryObject<Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().tab(ModTabs.MAIN)));
    }
}

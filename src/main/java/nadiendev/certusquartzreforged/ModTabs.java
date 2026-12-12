package nadiendev.certusquartzreforged;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final String TITLE_KEY = "itemGroup." + CertusQuartzReforged.MODID;

    public static final CreativeModeTab MAIN = new CreativeModeTab(CertusQuartzReforged.MODID) {
        @Override
        public ItemStack makeIcon() {
            return ModItems.CERTUS_QUARTZ_ORE.get().getDefaultInstance();
        }
    };

    private ModTabs() {
    }
}

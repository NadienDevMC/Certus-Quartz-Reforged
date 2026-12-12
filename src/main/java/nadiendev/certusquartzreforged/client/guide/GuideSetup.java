package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.compiler.TagCompilers;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Añade las etiquetas propias a la guía que AE2 trae integrada. */
@Mod.EventBusSubscriber(modid = CertusQuartzReforged.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GuideSetup {
    private GuideSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // el registro de AE2 es un HashMap sin sincronizar: se registra en el hilo principal
        event.enqueueWork(() -> {
            TagCompilers.register("JeiRecipe", new JeiRecipeTagCompiler());
            TagCompilers.register("CertusRecipe", new InscriberRecipeTagCompiler());
            TagCompilers.register("CertusOptionalSection", new OptionalSectionTagCompiler());
        });
    }
}

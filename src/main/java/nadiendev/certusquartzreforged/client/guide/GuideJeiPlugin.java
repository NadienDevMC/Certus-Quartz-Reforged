package nadiendev.certusquartzreforged.client.guide;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import net.minecraft.resources.Identifier;

/** Guarda el runtime de JEI para que la guía pueda dibujar sus recetas. */
@JeiPlugin
public class GuideJeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;

    static IJeiRuntime runtime() {
        return runtime;
    }

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(CertusQuartzReforged.MODID, "guide");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }
}

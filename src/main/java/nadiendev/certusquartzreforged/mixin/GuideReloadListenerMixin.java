package nadiendev.certusquartzreforged.mixin;

import appeng.client.guidebook.compiler.ParsedGuidePage;
import java.util.Map;
import nadiendev.certusquartzreforged.client.guide.GuideTranslations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Traduce las páginas propias de la guía de AE2 antes de que las indexe. */
@Mixin(targets = "appeng.client.guidebook.Guide$ReloadListener", remap = false)
public abstract class GuideReloadListenerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;"
            + "Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void certusquartzreforged$translatePages(Map<ResourceLocation, ParsedGuidePage> pages,
            ResourceManager resources, ProfilerFiller profiler, CallbackInfo callback) {
        GuideTranslations.apply(pages, resources);
    }
}

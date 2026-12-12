package nadiendev.certusquartzreforged.mixin;

import guideme.Guide;
import guideme.GuideBuilder;
import guideme.compiler.TagCompiler;
import nadiendev.certusquartzreforged.client.guide.JeiRecipeTagCompiler;
import nadiendev.certusquartzreforged.client.guide.OptionalSectionTagCompiler;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Añade las etiquetas JeiRecipe y CertusOptionalSection a la guía de AE2, que no admite extensiones de otros mods. */
@Mixin(value = GuideBuilder.class, remap = false)
public abstract class GuideBuilderMixin {
    @Shadow
    @Final
    private ResourceLocation id;

    @Inject(method = "build", at = @At("HEAD"))
    private void certusquartzreforged$addGuideTags(CallbackInfoReturnable<Guide> cir) {
        if ("ae2".equals(id.getNamespace())) {
            ((GuideBuilder) (Object) this)
                    .extension(TagCompiler.EXTENSION_POINT, new JeiRecipeTagCompiler())
                    .extension(TagCompiler.EXTENSION_POINT, new OptionalSectionTagCompiler());
        }
    }
}

package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.compiler.PageCompiler;
import appeng.client.guidebook.compiler.tags.BlockTagCompiler;
import appeng.client.guidebook.document.block.LytBlockContainer;
import appeng.client.guidebook.document.block.recipes.LytInscriberRecipe;
import appeng.libs.mdast.mdx.model.MdxJsxElementFields;
import appeng.recipes.handlers.InscriberRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/**
 * Etiqueta {@code <CertusRecipe id="..."/>}: dibuja esa receta del Inscriber sin JEI. La guía de AE2 en 1.19.2 solo sabe
 * buscar recetas por el item resultante ({@code RecipeFor}), que daría la de AE2 y no la de las menas.
 */
public class InscriberRecipeTagCompiler extends BlockTagCompiler {
    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        String id = element.getAttributeString("id", "");
        level.getRecipeManager().byKey(ResourceLocation.parse(id))
                .filter(InscriberRecipe.class::isInstance)
                .map(InscriberRecipe.class::cast)
                .ifPresentOrElse(recipe -> parent.append(new LytInscriberRecipe(recipe)),
                        () -> parent.appendError(compiler, "No existe la receta " + id, element));
    }
}

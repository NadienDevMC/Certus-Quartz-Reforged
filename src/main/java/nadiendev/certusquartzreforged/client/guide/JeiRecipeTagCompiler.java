package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.compiler.PageCompiler;
import appeng.client.guidebook.compiler.tags.BlockTagCompiler;
import appeng.client.guidebook.document.block.LytBlockContainer;
import appeng.libs.mdast.mdx.model.MdxJsxElementFields;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** Etiqueta {@code <JeiRecipe id="..."/>}: dibuja esa receta como la muestra JEI. Sin JEI no muestra nada. */
public class JeiRecipeTagCompiler extends BlockTagCompiler {
    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        if (!ModList.get().isLoaded("jei")) {
            return;
        }
        String id = element.getAttributeString("id", "");
        LytJeiRecipe.create(ResourceLocation.parse(id)).ifPresentOrElse(parent::append,
                () -> parent.appendError(compiler, "JEI no tiene la receta " + id, element));
    }
}

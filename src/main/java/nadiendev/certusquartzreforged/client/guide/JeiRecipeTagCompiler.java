package nadiendev.certusquartzreforged.client.guide;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** Etiqueta {@code <JeiRecipe id="..."/>}: dibuja esa receta como la muestra JEI. Sin JEI no muestra nada. */
public class JeiRecipeTagCompiler extends BlockTagCompiler {
    @Override
    public Set<String> getTagNames() {
        return Set.of("JeiRecipe");
    }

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

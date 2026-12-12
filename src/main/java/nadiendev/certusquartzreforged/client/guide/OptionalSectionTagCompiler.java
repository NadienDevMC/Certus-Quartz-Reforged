package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.compiler.PageCompiler;
import appeng.client.guidebook.compiler.tags.BlockTagCompiler;
import appeng.client.guidebook.document.block.LytBlockContainer;
import appeng.libs.mdast.mdx.model.MdxJsxElementFields;
import appeng.libs.mdast.model.MdAstParent;
import net.minecraftforge.fml.ModList;

/**
 * Etiqueta {@code <CertusOptionalSection modId="...">}: muestra su contenido solo si ese mod está cargado, o solo si
 * falta cuando empieza por {@code !}. La guía de AE2 en 1.19.2 no trae secciones opcionales.
 */
public class OptionalSectionTagCompiler extends BlockTagCompiler {
    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        String modId = element.getAttributeString("modId", "");
        if (modId.isEmpty()) {
            parent.appendError(compiler, "Missing modId attribute.", element);
            return;
        }
        boolean negated = modId.startsWith("!");
        if (ModList.get().isLoaded(negated ? modId.substring(1) : modId) != negated) {
            compiler.compileBlockContext((MdAstParent<?>) element, parent);
        }
    }
}

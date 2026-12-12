package nadiendev.certusquartzreforged.client.guide;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Set;
import net.minecraftforge.fml.ModList;

/**
 * Etiqueta {@code <CertusOptionalSection modId="...">}: muestra su contenido solo si ese mod está cargado, o solo si
 * falta cuando empieza por {@code !}. La GuideME de 1.20.1 no trae {@code OptionalSection}.
 */
public class OptionalSectionTagCompiler extends BlockTagCompiler {
    @Override
    public Set<String> getTagNames() {
        return Set.of("CertusOptionalSection");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields element) {
        String modId = element.getAttributeString("modId", "");
        if (modId.isEmpty()) {
            parent.appendError(compiler, "Missing modId attribute.", element);
            return;
        }
        boolean negated = modId.startsWith("!");
        if (ModList.get().isLoaded(negated ? modId.substring(1) : modId) != negated) {
            compiler.compileBlockContext(element.children(), parent);
        }
    }
}

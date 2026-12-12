package nadiendev.certusquartzreforged.client.guide;

import appeng.client.guidebook.compiler.PageCompiler;
import appeng.client.guidebook.compiler.ParsedGuidePage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/**
 * La guía de AE2 en 1.19.2 no tiene traducciones: cargaría {@code ae2guide/_es_es/} como páginas aparte. Para las páginas
 * de este mod se quitan esas copias y la del idioma activo sustituye a la inglesa.
 */
public final class GuideTranslations {
    private static final Logger LOGGER = LogUtils.getLogger();

    private GuideTranslations() {
    }

    public static void apply(Map<ResourceLocation, ParsedGuidePage> pages, ResourceManager resources) {
        String prefix = "_" + Minecraft.getInstance().getLanguageManager().getSelected().getCode() + "/";
        List<ResourceLocation> translations = new ArrayList<>();
        for (ResourceLocation id : pages.keySet()) {
            if (CertusQuartzReforged.MODID.equals(id.getNamespace()) && id.getPath().startsWith("_")) {
                translations.add(id);
            }
        }
        for (ResourceLocation id : translations) {
            pages.remove(id);
            if (id.getPath().startsWith(prefix)) {
                ResourceLocation original = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                        id.getPath().substring(prefix.length()));
                parse(resources, id, original).ifPresent(page -> pages.put(original, page));
            }
        }
    }

    // El texto traducido se vuelve a leer con la id de la página original, para que enlaces e índices sigan igual
    private static Optional<ParsedGuidePage> parse(ResourceManager resources, ResourceLocation translation,
            ResourceLocation original) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(translation.getNamespace(),
                "ae2guide/" + translation.getPath());
        Optional<Resource> resource = resources.getResource(file);
        if (resource.isEmpty()) {
            return Optional.empty();
        }
        try (InputStream input = resource.get().open()) {
            return Optional.of(PageCompiler.parse(resource.get().sourcePackId(), original, input));
        } catch (IOException error) {
            LOGGER.error("No se pudo leer la página de la guía {}", file, error);
            return Optional.empty();
        }
    }
}

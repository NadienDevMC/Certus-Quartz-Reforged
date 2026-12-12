package nadiendev.certusquartzreforged.datagen.providers;

import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModBlocks;
import nadiendev.certusquartzreforged.ModTabs;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.LanguageProvider;

/** Todos los idiomas del mod: cada entrada lleva el texto en inglés y en español. */
public class ModLanguageProvider extends LanguageProvider {
    private final boolean spanish;

    public ModLanguageProvider(DataGenerator generator, String locale) {
        super(generator, CertusQuartzReforged.MODID, locale);
        this.spanish = locale.startsWith("es_");
    }

    @Override
    protected void addTranslations() {
        add(ModTabs.TITLE_KEY, "Certus Quartz Reforged");
        addBlock(ModBlocks.CERTUS_QUARTZ_ORE,
                text("Certus Quartz Ore", "Mena de cuarzo certus"));
        addBlock(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE,
                text("Deepslate Certus Quartz Ore", "Mena de cuarzo certus de pizarra profunda"));
        addBlock(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE,
                text("Charged Certus Quartz Ore", "Mena de cuarzo certus cargado"));
        addBlock(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE,
                text("Deepslate Charged Certus Quartz Ore", "Mena de cuarzo certus cargado de pizarra profunda"));
    }

    private String text(String english, String spanishText) {
        return spanish ? spanishText : english;
    }
}

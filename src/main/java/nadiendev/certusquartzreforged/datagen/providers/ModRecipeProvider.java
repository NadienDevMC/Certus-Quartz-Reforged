package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import mekanism.api.datagen.recipe.builder.CombinerRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NeverCondition;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        InscriberRecipeBuilder.inscribe(items.getOrThrow(ModTags.CERTUS_ORES), AEItems.CERTUS_QUARTZ_DUST, 2)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(output, id("inscriber/certus_quartz_dust_from_ore"));

        ModLoadedCondition mekanism = new ModLoadedCondition("mekanism");
        enriching(id("mekanism/certus_quartz_dust_from_ore"),
                ingredient(ModTags.CERTUS_ORES),
                template(AEItems.CERTUS_QUARTZ_DUST, 4),
                mekanism);
        enriching(id("mekanism/certus_quartz_crystal_from_dust"),
                IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                template(AEItems.CERTUS_QUARTZ_CRYSTAL, 1),
                mekanism);

        combining(mekanism, Tags.BlockItems.COBBLESTONES_NORMAL.item(),
                ModItems.CERTUS_QUARTZ_ORE, "certus_quartz_ore_from_dust");
        combining(mekanism, Tags.BlockItems.COBBLESTONES_DEEPSLATE.item(),
                ModItems.DEEPSLATE_CERTUS_QUARTZ_ORE, "deepslate_certus_quartz_ore_from_dust");

        // Anula la receta de Mekanism polvo -> silicio, que usa la misma entrada que polvo -> cristal.
        // El silicio se sigue obteniendo en el horno.
        enriching(Identifier.fromNamespaceAndPath("mekanism", "compat/ae2/certus_quartz_dust_to_silicon"),
                IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                template(AEItems.SILICON, 2),
                NeverCondition.INSTANCE);
    }

    private void enriching(Identifier id, ItemStackIngredient input, ItemStackTemplate result, ICondition condition) {
        ItemStackToItemStackRecipeBuilder.enriching(input, result)
                .addCondition(condition)
                .ignoreUnlockCriteria()
                .save(output, id);
    }

    private void combining(ModLoadedCondition mekanism, TagKey<Item> cobblestone, ItemLike ore, String name) {
        CombinerRecipeBuilder.combining(IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST, 8),
                        ingredient(cobblestone),
                        template(ore, 1))
                .addCondition(mekanism)
                .ignoreUnlockCriteria()
                .save(output, id("mekanism/" + name));
    }

    // En datagen los tags se piden al contexto, no al registro real
    private ItemStackIngredient ingredient(TagKey<Item> tag) {
        return IngredientCreatorAccess.item().from(items, tag);
    }

    private static ItemStackTemplate template(ItemLike item, int count) {
        return new ItemStackTemplate(item.asItem(), count);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

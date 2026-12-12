package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import java.util.concurrent.CompletableFuture;
import mekanism.api.recipes.basic.BasicCombinerRecipe;
import mekanism.api.recipes.basic.BasicEnrichingRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NeverCondition;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    // Los builders de Mekanism piden un ItemStack, que no se puede crear en datagen (componentes sin enlazar):
    // las recetas se crean directamente con ItemStackTemplate
    @Override
    protected void buildRecipes() {
        InscriberRecipeBuilder.inscribe(items.getOrThrow(ModTags.CERTUS_ORES), AEItems.CERTUS_QUARTZ_DUST, 2)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(output, id("inscriber/certus_quartz_dust_from_ore"));

        ModLoadedCondition mekanism = new ModLoadedCondition("mekanism");
        save(id("mekanism/certus_quartz_dust_from_ore"),
                new BasicEnrichingRecipe(ingredient(ModTags.CERTUS_ORES),
                        template(AEItems.CERTUS_QUARTZ_DUST, 4)),
                mekanism);
        save(id("mekanism/certus_quartz_crystal_from_dust"),
                new BasicEnrichingRecipe(IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                        template(AEItems.CERTUS_QUARTZ_CRYSTAL, 1)),
                mekanism);

        combining(mekanism, Tags.Items.COBBLESTONES_NORMAL,
                ModItems.CERTUS_QUARTZ_ORE, "certus_quartz_ore_from_dust");
        combining(mekanism, Tags.Items.COBBLESTONES_DEEPSLATE,
                ModItems.DEEPSLATE_CERTUS_QUARTZ_ORE, "deepslate_certus_quartz_ore_from_dust");

        // Anula la receta de Mekanism polvo -> silicio, que usa la misma entrada que polvo -> cristal.
        // El silicio se sigue obteniendo en el horno.
        save(Identifier.fromNamespaceAndPath("mekanism", "compat/ae2/certus_quartz_dust_to_silicon"),
                new BasicEnrichingRecipe(IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                        template(AEItems.SILICON, 2)),
                NeverCondition.INSTANCE);
    }

    private void combining(ModLoadedCondition mekanism, TagKey<Item> cobblestone, ItemLike ore, String name) {
        save(id("mekanism/" + name),
                new BasicCombinerRecipe(IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST, 8),
                        ingredient(cobblestone),
                        template(ore, 1)),
                mekanism);
    }

    private void save(Identifier id, Recipe<?> recipe, ICondition condition) {
        output.accept(ResourceKey.create(Registries.RECIPE, id), recipe, null, condition);
    }

    // El from(TagKey) de Mekanism mira el registro real, que en datagen aún no tiene los tags
    private ItemStackIngredient ingredient(TagKey<Item> tag) {
        return IngredientCreatorAccess.item().from(Ingredient.of(items.getOrThrow(tag)));
    }

    private static ItemStackTemplate template(ItemLike item, int count) {
        return new ItemStackTemplate(item.asItem(), count);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Certus Quartz Reforged recipes";
        }
    }
}

package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import java.util.concurrent.CompletableFuture;
import mekanism.api.datagen.recipe.builder.CombinerRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import nadiendev.certusquartzreforged.CertusQuartzReforged;
import nadiendev.certusquartzreforged.ModItems;
import nadiendev.certusquartzreforged.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.FalseCondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        InscriberRecipeBuilder.inscribe(ModTags.CERTUS_ORES, AEItems.CERTUS_QUARTZ_DUST, 2)
                .setMode(InscriberProcessType.INSCRIBE)
                .save(output, id("inscriber/certus_quartz_dust_from_ore"));

        ModLoadedCondition mekanism = new ModLoadedCondition("mekanism");
        ItemStackToItemStackRecipeBuilder.enriching(
                        IngredientCreatorAccess.item().from(ModTags.CERTUS_ORES),
                        new ItemStack(AEItems.CERTUS_QUARTZ_DUST, 4))
                .addCondition(mekanism)
                .build(output, id("mekanism/certus_quartz_dust_from_ore"));
        ItemStackToItemStackRecipeBuilder.enriching(
                        IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                        new ItemStack(AEItems.CERTUS_QUARTZ_CRYSTAL))
                .addCondition(mekanism)
                .build(output, id("mekanism/certus_quartz_crystal_from_dust"));

        combining(output, mekanism, Tags.Items.COBBLESTONES_NORMAL,
                ModItems.CERTUS_QUARTZ_ORE, "certus_quartz_ore_from_dust");
        combining(output, mekanism, Tags.Items.COBBLESTONES_DEEPSLATE,
                ModItems.DEEPSLATE_CERTUS_QUARTZ_ORE, "deepslate_certus_quartz_ore_from_dust");

        // Anula la receta de Mekanism polvo -> silicio, que usa la misma entrada que polvo -> cristal.
        // El silicio se sigue obteniendo en el horno.
        ItemStackToItemStackRecipeBuilder.enriching(
                        IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST),
                        new ItemStack(AEItems.SILICON, 2))
                .addCondition(FalseCondition.INSTANCE)
                .build(output, ResourceLocation.fromNamespaceAndPath(
                        "mekanism", "compat/ae2/certus_quartz_dust_to_silicon"));
    }

    private static void combining(RecipeOutput output, ModLoadedCondition mekanism, TagKey<Item> cobblestone,
            ItemLike ore, String name) {
        CombinerRecipeBuilder.combining(
                        IngredientCreatorAccess.item().from(AEItems.CERTUS_QUARTZ_DUST, 8),
                        IngredientCreatorAccess.item().from(cobblestone),
                        new ItemStack(ore))
                .addCondition(mekanism)
                .build(output, id("mekanism/" + name));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CertusQuartzReforged.MODID, path);
    }
}

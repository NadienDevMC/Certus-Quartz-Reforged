package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.BlockLoot;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTables;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockLootProvider extends LootTableProvider {
    public ModBlockLootProvider(DataGenerator generator) {
        super(generator);
    }

    @Override
    protected List<Pair<Supplier<Consumer<BiConsumer<ResourceLocation, LootTable.Builder>>>, LootContextParamSet>> getTables() {
        return List.of(Pair.of(Ores::new, LootContextParamSets.BLOCK));
    }

    // Solo se validan las tablas propias: por defecto exigiría también todas las de vanilla
    @Override
    protected void validate(Map<ResourceLocation, LootTable> tables, ValidationContext context) {
        tables.forEach((id, table) -> LootTables.validate(context, id, table));
    }

    private static class Ores extends BlockLoot {
        @Override
        protected void addTables() {
            oreDrops(ModBlocks.CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
            oreDrops(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
            oreDrops(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
            oreDrops(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
        }

        private void oreDrops(Block block, ItemLike crystal) {
            add(block, createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                    LootItem.lootTableItem(crystal)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                            .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE)))));
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return ModBlocks.BLOCKS.getEntries().stream().<Block>map(RegistryObject::get).toList();
        }
    }
}

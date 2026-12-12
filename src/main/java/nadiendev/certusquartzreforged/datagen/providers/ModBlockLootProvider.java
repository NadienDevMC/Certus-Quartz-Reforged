package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import java.util.Set;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    protected void generate() {
        oreDrops(ModBlocks.CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
        oreDrops(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
        oreDrops(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
        oreDrops(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
    }

    private void oreDrops(Block block, ItemLike crystal) {
        add(block, createSilkTouchDispatchTable(block, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(block,
                LootItem.lootTableItem(crystal)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))
                        .apply(ApplyBonusCount.addOreBonusCount(
                                enchantments.getOrThrow(Enchantments.FORTUNE))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList();
    }
}

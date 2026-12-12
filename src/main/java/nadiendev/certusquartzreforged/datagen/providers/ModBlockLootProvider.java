package nadiendev.certusquartzreforged.datagen.providers;

import appeng.core.definitions.AEItems;
import java.util.Set;
import nadiendev.certusquartzreforged.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        oreDrops(ModBlocks.CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
        oreDrops(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL);
        oreDrops(ModBlocks.CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
        oreDrops(ModBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE.get(), AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED);
    }

    private void oreDrops(Block block, ItemLike crystal) {
        add(block, createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(crystal)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(
                                registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get).toList();
    }
}

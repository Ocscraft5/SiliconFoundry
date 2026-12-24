package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.references.Blocks;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModBlockLootTablesProvider extends BlockLootSubProvider {
    public ModBlockLootTablesProvider( HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        /**
         * 掉落自身
         * */
        dropSelf(ModBlocks.TEST_BLOCK_2.get());
        /**
         * 矿石写法
         单个:
         add(ModBlocks.ICE_ETHER_ORE.get(),block -> createOreDrop(ModBlocks.ICE_ETHER_ORE.get(), ModItems.RAW_TEST_ORE.get()));
         多个:
         * */
        add(ModBlocks.ICE_ETHER_ORE.get(),
                block -> createCopperLikeOreDrops(ModBlocks.ICE_ETHER_ORE.get(), ModItems.RAW_TEST_ORE.get(),1.0F,2.0F));
    }
    /**
     * 像铜矿一样的掉落物
     * */
    protected LootTable.Builder createCopperLikeOreDrops(Block block,Item item,float min,float max) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(
                block,
                (LootPoolEntryContainer.Builder<?>)this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(Items.RAW_COPPER)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min,max)))
                                .apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                )
        );
    }

    /**检测有没有注册战利品，没有则报错，没有战利品在方块注册时加上noLootTable()
     */
//    @Override
//    protected Iterable<Block> getKnownBlocks() {
//
//        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
//    }


}


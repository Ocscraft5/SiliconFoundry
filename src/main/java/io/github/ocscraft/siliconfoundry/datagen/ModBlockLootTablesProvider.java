package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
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
import org.jetbrains.annotations.NotNull;

import java.util.Set;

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
        dropSelf(ModBlocks.ROLLING_MACHINE.get());
        /**
         * 矿石写法
         单个:
         add(ModBlocks.ICE_ETHER_ORE.get(),block -> createOreDrop(ModBlocks.ICE_ETHER_ORE.get(), ModItems.RAW_TEST_ORE.get()));
         多个:
         * */
        add(ModBlocks.ICE_ETHER_ORE.get(),
                block -> createCopperLikeOreDrops(ModBlocks.ICE_ETHER_ORE.get(), ModItems.RAW_TEST_ORE.get(),1.0F,2.0F));
        // 其余方块：挖掉掉自己（否则 getKnownBlocks() 校验会报 Missing loottable）
        dropSelf(ModBlocks.ICE_ETHER_BLOCK.get());
        dropSelf(ModBlocks.RAW_ICE_ETHER_BLOCK.get());
        dropSelf(ModBlocks.ELECTRONIC_DECORATION_BLOCKS.get());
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
     *
     * 必须覆写！父类默认返回整个 BuiltInRegistries.BLOCK（含原版与所有其它 mod 的方块），
     * 父类的 generate() 会逐个校验有没有掉落表，缺了就抛
     * IllegalStateException: Missing loottable 'minecraft:blocks/stone' for 'minecraft:stone'。
     * 这里只返回本 mod 注册的方块。
     */
    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {

        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }


}


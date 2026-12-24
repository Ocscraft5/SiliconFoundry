package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 物品模型 datagen。原来手写在
 * src/main/resources/assets/siliconfoundry/models/item/ 下的 JSON 已全部搬到这里
 * （first / memory_ddr1 / test_block_2；cpu8086 本来就已经是 datagen 的）。
 */
public class ModItemModelsProvider extends ItemModelProvider {
    public ModItemModelsProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SiliconFoundry.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // 普通物品：parent = minecraft:item/generated，layer0 = siliconfoundry:item/<注册名>
        // → models/item/<name>.json
        basicItem(ModItems.CPU8086.get());
        basicItem(ModItems.FIRST.get());
        basicItem(ModItems.MEMORY_DDR1.get());
        basicItem(ModItems.DIRT_CAKE.get());
        basicItem(ModItems.COPPER_PLATE.get());
        basicItem(ModItems.COPPER_STICK.get());
        basicItem(ModItems.IRON_PLATE.get());
        basicItem(ModItems.IRON_STICK.get());


        // 方块物品 test_block_2 的模型不在这里生成：
        // 它的 parent 是 siliconfoundry:block/test_block_2，而那个方块模型由
        // ModBlockStatesProvider 生成，此时还没写入磁盘，simpleBlockItem() 的
        // getExistingFile 存在性检查会抛 "Model at siliconfoundry:block/test_block_2 does not exist"。
        // 正确做法是在 BlockStateProvider 里用 simpleBlockItem(block, modelFile)，
        // 见 ModBlockStatesProvider#furnaceBlock。
    }
}

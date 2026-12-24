package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * 中文语言文件 datagen。原来手写的
 * src/main/resources/assets/siliconfoundry/lang/zh_cn.json 已全部搬到这里
 * （键值原样保留；另外保留了之前就写在 provider 里的 CPU8086 一条）。
 */
public class ModZhCnLangProvider extends LanguageProvider {
    public ModZhCnLangProvider(PackOutput output) {
        super(output, SiliconFoundry.MOD_ID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        // ---- 物品 / 方块 ----
        add(ModItems.FIRST.get(), "测试物品1");
        add(ModItems.MEMORY_DDR1.get(), "ddr1内存");
        add(ModItems.COPPER_PLATE.get(),"铜板");
        add(ModItems.DIRT_CAKE.get(),"泥巴糕");
        add(ModItems.IRON_PLATE.get(),"铁板");
        add(ModItems.IRON_STICK.get(),"铁棒");
        add(ModItems.COPPER_STICK.get(),"铜棒");
        add(ModBlocks.TEST_BLOCK_2.get(), "测试方块2");
        add(ModBlocks.ROLLING_MACHINE.get(), "卷板机");



        // 原来 provider 里就有的一条（手写 json 里没有，保留）
        add(ModItems.CPU8086.get(), "CPU8086");

        // ---- 创造模式物品栏标题 ----
        add("itemGroup.siliconfoundry", "硅铸");


        // ---- 配置界面 ----
        add("siliconfoundry.configuration.title", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.section.siliconfoundry.common.toml", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.section.siliconfoundry.common.toml.title", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.items", "Item List");
        add("siliconfoundry.configuration.logDirtBlock", "Log Dirt Block");
        add("siliconfoundry.configuration.magicNumberIntroduction", "Magic Number Text");
        add("siliconfoundry.configuration.magicNumber", "Magic Number");

        // ---- 物品 tooltip（zh_cn 手写 json 独有的一条）----
        add("tooltip.siliconfoundry.memory_ddr1", "ddr1");
    }
}

package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * 英文语言文件 datagen。原来手写的
 * src/main/resources/assets/siliconfoundry/lang/en_us.json 已全部搬到这里
 * （键值原样保留，包括遗留的 example_block / example_item 两条和 config 的几条）。
 */
public class ModEnUsLangProvider extends LanguageProvider {
    public ModEnUsLangProvider(PackOutput output) {
        super(output, SiliconFoundry.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // ---- 物品 / 方块：用 add(Item|Block, 名字) 会自动拼成 item./block.<modid>.<注册名> ----
        add(ModItems.FIRST.get(), "first");
        add(ModItems.MEMORY_DDR1.get(), "DDR1memory");
        add(ModBlocks.TEST_BLOCK_2.get(), "Test Block 2");

        // ---- 创造模式物品栏标题（CreativeModTabs 里 Component.translatable("itemGroup.siliconfoundry")）----
        add("itemGroup.siliconfoundry", "Silicon Foundry Tab");

        // ---- 遗留：MDK 示例方块/物品的翻译，对应对象已删除，但手写 json 里有，原样保留 ----
        add("block.siliconfoundry.example_block", "Example Block");
        add("item.siliconfoundry.example_item", "Example Item");

        // ---- NeoForge 配置界面的标题/条目（Config.java 里的配置项）----
        add("siliconfoundry.configuration.title", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.section.siliconfoundry.common.toml", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.section.siliconfoundry.common.toml.title", "Silicon Foundry Configs");
        add("siliconfoundry.configuration.items", "Item List");
        add("siliconfoundry.configuration.logDirtBlock", "Log Dirt Block");
        add("siliconfoundry.configuration.magicNumberIntroduction", "Magic Number Text");
        add("siliconfoundry.configuration.magicNumber", "Magic Number");
    }
}

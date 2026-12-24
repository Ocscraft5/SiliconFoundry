package io.github.ocscraft.siliconfoundry.datagen;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 方块状态 + 方块模型的 datagen。原来手写在
 * src/main/resources/assets/siliconfoundry/blockstates|models/block 下的 JSON 已全部搬到这里。
 */
public class ModBlockStatesProvider extends BlockStateProvider {

    public ModBlockStatesProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, SiliconFoundry.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        furnaceBlock(ModBlocks.TEST_BLOCK_2.get());
        rollingMachine(ModBlocks.ROLLING_MACHINE.get());
    }

    /** 卷板机：直接复用原版熔炉的贴图（furnace_front / furnace_side / furnace_top），不新建贴图。 */
    private void rollingMachine(Block block) {
        ModelFile model = models().orientable("rolling_machine",
                mcLoc("block/furnace_side"), mcLoc("block/furnace_front"), mcLoc("block/furnace_top"));
        simpleBlock(block, model);
        simpleBlockItem(block, model);
    }

    /**
     * 给「熔炉类」方块（继承 {@code AbstractFurnaceBlock}，带 FACING + LIT 两个状态）生成：
     *
     * <ul>
     *   <li>两个方块模型（parent 都是 {@code minecraft:block/orientable}）：
     *       <pre>
     *       models/block/test_block_2.json     → front = test_block_2_front
     *       models/block/test_block_2_on.json  → front = test_block_2_front_on
     *       </pre>
     *       side 都是 test_block_2_side，top 都是 test_block_2_top。</li>
     *   <li>blockstates/test_block_2.json —— 4 个朝向 × 2 个点燃态 = 8 个 variant。</li>
     * </ul>
     *
     * <p><b>角度为什么对得上？</b> {@code horizontalBlock(block, state -> 模型)} 内部算的是
     * {@code (facing.toYRot() + DEFAULT_ANGLE_OFFSET) % 360}，而 {@code DEFAULT_ANGLE_OFFSET = 180}：
     * north→0、east→90、south→180、west→270，和原版熔炉 blockstate 一模一样。
     * （不写 offset 的话 toYRot 是 south=0/west=90/north=180/east=270，会整体转反 180°。）
     *
     * <p><b>为什么不用 cubeAll？</b> cubeAll 只会生成一个「六面同一张贴图、无朝向、无点燃态」的普通模型，
     * 而且它要的贴图叫 {@code block/<注册名>.png}，我们只有 _front / _front_on / _side / _top 四张，
     * 会直接抛 {@code Texture siliconfoundry:block/test_block_2 does not exist}。
     */
    private void furnaceBlock(Block block) {
        // models().orientable(模型名, side, front, top) → 生成 models/block/<模型名>.json
        ModelFile off = models().orientable("test_block_2",
                modLoc("block/test_block_2_side"),
                modLoc("block/test_block_2_front"),
                modLoc("block/test_block_2_top"));
        ModelFile on = models().orientable("test_block_2_on",
                modLoc("block/test_block_2_side"),
                modLoc("block/test_block_2_front_on"),
                modLoc("block/test_block_2_top"));

        // 按 LIT 状态挑模型；rotationY 由 horizontalBlock 内部按 FACING 自动算（含 180° 偏移）
        horizontalBlock(block, state -> state.getValue(AbstractFurnaceBlock.LIT) ? on : off);

        // 方块物品的模型：models/item/test_block_2.json → {"parent": "siliconfoundry:block/test_block_2"}
        // 只能在这里生成：模型文件是同一个 provider 刚写出来的；放到 ItemModelProvider 里
        // 会因 getExistingFile 检查时文件还不存在而抛 "Model ... does not exist"。
        simpleBlockItem(block, off);
    }
}

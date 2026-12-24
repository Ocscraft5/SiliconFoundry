package io.github.ocscraft.siliconfoundry.block;

import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * 测试方块2 —— 一个「和原版熔炉行为完全一致」的工作方块。
 *
 * <h2>为什么是 {@code extends FurnaceBlock}，而不是自己写一遍？</h2>
 * 原版熔炉的行为分三层：
 * <ol>
 *   <li>{@link net.minecraft.world.level.block.AbstractFurnaceBlock} —— 方块层：朝向(FACING)与燃烧状态(LIT)两个方块状态、
 *       右键打开界面、漏斗/比较器支持、破坏时吐出内容物与经验。</li>
 *   <li>{@link net.minecraft.world.level.block.FurnaceBlock} —— 具体熔炉：创建 {@code FurnaceBlockEntity}、
 *       把 ticker 挂上去、开启容器、在燃烧时喷火焰与烟雾粒子。</li>
 *   <li>{@code FurnaceBlockEntity} —— 逻辑层：8 个槽位（输入/燃料/输出）、烧炼进度、配方匹配、经验累积、光照同步。</li>
 * </ol>
 * 我们只继承第 2 层，第 1、3 层原样复用。于是「逻辑行为全部一致」不是靠我们抄得像，而是因为
 * <b>跑的就是原版那份代码</b>。我们一行行为逻辑都没重写，只做三件事：给方块一个名字、给一个方块实例、
 * 把方块挂进原版熔炉的方块实体类型。
 *
 * <h2>为什么不能继承 {@code AbstractFurnaceBlock}？</h2>
 * 因为我们要复用原版的 {@code BlockEntityType.FURNACE}，而这个类型的「合法方块集合」是
 * {@code {minecraft:furnace}}，其公共父类是 {@code FurnaceBlock}。NeoForge 的
 * {@code BlockEntityTypeAddBlocksEvent} 有一条硬性校验：新加入的方块，其类必须能赋值给现有合法方块的公共父类
 * （见 {@code BlockEntityTypeAddBlocksEvent#addValidBlock}）。若我们直接继承 {@code AbstractFurnaceBlock}，
 * 就会抛 {@code IllegalArgumentException}。所以必须 {@code extends FurnaceBlock}。
 *
 * <h2>为什么一个字面量上的「方块 id」要单独定义常量？</h2>
 * 字符串 id 在三个地方必须一致，容易写错：
 * <ul>
 *   <li>这里（注册名）</li>
 *   <li>资源文件：{@code assets/siliconfoundry/blockstates/test_block_2.json}、{@code models/block/test_block_2.json}</li>
 *   <li>语言文件：{@code block.siliconfoundry.test_block_2}</li>
 * </ul>
 * 抽成常量后，改名字只需要改一处，再由 {@link ModBlocks} 统一引用。
 *
 * <h2>关于 {@code codec()}</h2>
 * {@code FurnaceBlock} 用 {@code simpleCodec(FurnaceBlock::new)} 声明了 {@code CODEC}。父类的
 * {@code codec()} 返回类型是具体的 {@code MapCodec<FurnaceBlock>}（不是通配符），而 {@code MapCodec<T>} 是不可变的，
 * 所以子类<b>无法</b>用 {@code MapCodec<TestBlock2>} 去覆盖它——这是 Java 泛型 + 原版返回值设计的限制，不是我们写错了。
 * 这里不覆盖，直接继承原版 codec。实际影响为零：方块实例的序列化走的是方块状态(BlockState)与
 * {@code BuiltInRegistries.BLOCK} 的注册名，codec 只在极少数把方块当对象解析的场合用到。
 */
public class TestBlock2 extends FurnaceBlock {

    /** 方块的注册名，同时决定资源文件路径。必须全小写、只能用 [a-z0-9_]。 */
    public static final String ID = "test_block_2";

    /**
     * 方块属性。这里<b>逐项对齐</b>原版熔炉（见 {@code Blocks.FURNACE}），保证手感一致：
     * <ul>
     *   <li>{@code mapColor(STONE)} —— 地图上显示的颜色，石头灰。</li>
     *   <li>{@code instrument(BASEDRUM)} —— 放在音符盒下面发出的音色。</li>
     *   <li>{@code requiresCorrectToolForDrops()} —— 必须用正确工具（镐）才掉落。
     *       注意这还依赖数据包标签 {@code minecraft:mineable/pickaxe}，见
     *       {@code data/minecraft/tags/block/mineable/pickaxe.json}。</li>
     *   <li>{@code strength(3.5F)} —— 硬度 3.5、爆炸抗性 3.5（原版熔炉就是这个值）。</li>
     *   <li>{@code lightLevel(...)} —— 燃烧时发光等级 13。这里读的 {@code LIT} 是从
     *       {@code AbstractFurnaceBlock} 继承来的方块状态属性，和原版用法一致。</li>
     * </ul>
     *
     * <p><b>为什么叫 {@code createProperties()} 而不叫 {@code properties()}？</b>
     * 因为 {@code BlockBehaviour} 自己已经有一个 {@code public static Properties properties()}。
     * Java 里子类的静态方法不能「隐藏后改语义」到名称完全相同的位置——名称一撞就报
     * 「覆盖的方法为 static」。所以换一个名字。
     */
    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.5F)
                .lightLevel(state -> state.getValue(LIT) ? 13 : 0);
    }

    /**
     * 唯一的构造方法。NeoForge 的 {@code DeferredRegister.Blocks#registerBlock} 需要一个
     * {@code Function<Properties, ? extends Block>}，所以签名必须收一个 {@link BlockBehaviour.Properties}。
     * 不做任何额外初始化——父类 {@code AbstractFurnaceBlock} 的构造方法里已经注册好了
     * 默认方块状态（FACING=NORTH、LIT=false）。
     */
    public TestBlock2(BlockBehaviour.Properties properties) {
        super(properties);
    }
}

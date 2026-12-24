package io.github.ocscraft.siliconfoundry.block;

import io.github.ocscraft.siliconfoundry.SiliconFoundry;
import io.github.ocscraft.siliconfoundry.item.ModItems;
import io.github.ocscraft.siliconfoundry.machine.RollingMachineBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 本 mod 所有方块 / 方块物品的注册中心。
 *
 * <h2>做一个「工作方块」到底要注册几样东西？</h2>
 * 一个能放、能敲、能在创造模式物品栏里拿到的方块，最少需要四样：
 * <ol>
 *   <li><b>Block 实例</b> —— {@link #TEST_BLOCK_2}，进 {@code minecraft:block} 注册表。</li>
 *   <li><b>BlockItem 实例</b> —— {@link #TEST_BLOCK_2_ITEM}，进 {@code minecraft:item} 注册表。
 *       没有它，方块只能靠 {@code /setblock} 放，玩家手里拿不到。</li>
 *   <li><b>BlockEntityType 的「合法方块」集合</b> —— 见 {@link #addBlockEntityValidBlocks}。
 *       这一步是新手最容易漏、也最难自己查出来的。</li>
 *   <li><b>资源文件</b> —— blockstate / model / 贴图 / 语言文件 / 掉落表。</li>
 * </ol>
 *
 * <h2>为什么第 3 步会漏掉？—— 关键机制</h2>
 * 我们复用的是原版的 {@code BlockEntityType.FURNACE}（因为 {@code FurnaceBlock#newBlockEntity}
 * 直接 new 了一个原版 {@code FurnaceBlockEntity}，它的 {@code getType()} 永远是
 * {@code BlockEntityType.FURNACE}）。而 {@code BlockEntityType} 内部有一个 {@code validBlocks} 集合，
 * 里面原本只有 {@code minecraft:furnace}。
 *
 * <p>世界在放置方块实体时会检查（见原版 {@code LevelChunk} 第 392 行）：
 * <pre>{@code
 * if (!blockEntity.getType().isValid(blockstate)) { ... 丢弃这个方块实体 ... }
 * }</pre>
 * 如果我们的方块不在 {@code FURNACE} 的 {@code validBlocks} 里，方块实体会被<b>静默丢弃</b>：
 * 方块看着正常，但一右键什么都打不开、也没有烧炼逻辑。这是本任务里最典型的坑。
 *
 * <p>NeoForge 提供了 {@link BlockEntityTypeAddBlocksEvent} 来安全地往这个集合里加方块，
 * 文档明确要求「请用这个事件，不要直接改 {@code BlockEntityType}」。
 * 它是<b>模组总线事件</b>（{@code IModBusEvent}），所以要挂在 {@code IEventBus modEventBus} 上，
 * 而不是 {@code NeoForge.EVENT_BUS}——挂错了就永远不会触发。
 */
public final class ModBlocks {





    private static <T extends Block> void registerBlockItems(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static  <T extends Block> DeferredBlock<T> registerBlocks(String name, Supplier<T> block) {
        DeferredBlock<T> blocks = BLOCKS.register(name, block);
        registerBlockItems(name, blocks);
        return blocks;
    }

    /**
     * 方块注册表。{@code createBlocks(MOD_ID)} 让所有注册名自动带上 {@code siliconfoundry:} 命名空间。
     * 用 {@code DeferredRegister} 而不是直接在静态块里 {@code Registry.register}，
     * 是因为注册时机必须由 NeoForge 控制，静态初始化顺序不可控。
     */
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SiliconFoundry.MOD_ID);

    /** 物品注册表。方块物品必须注册在 item 注册表里，这是两个独立的注册表。 */
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SiliconFoundry.MOD_ID);

    /**
     * 测试方块2。
     *
     * <p>{@code registerBlock(名字, 构造方法引用, 属性)} 是 {@code DeferredRegister.Blocks} 提供的
     * 「自定义方块类」注册入口；如果方块就是普通 {@code Block}，用 {@code registerSimpleBlock} 更省事。
     */
    public static final DeferredBlock<Block> ICE_ETHER_BLOCK =
            registerBlocks("ice_ether_block", () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 6.0F)));
    public static final DeferredBlock<Block> RAW_ICE_ETHER_BLOCK =
            registerBlocks("raw_ice_ether_block", () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 3.0F)));
    public static final DeferredBlock<Block> ICE_ETHER_ORE =
            registerBlocks("ice_ether_ore", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final DeferredBlock<Block> ELECTRONIC_DECORATION_BLOCKS  =
            registerBlocks("electronic_decoration_blocks",()->new Block(BlockBehaviour.Properties.of().strength(1.5F, 3.0F)));

    public static final DeferredBlock<TestBlock2> TEST_BLOCK_2 =
            BLOCKS.registerBlock(TestBlock2.ID, TestBlock2::new, TestBlock2.createProperties());



    /**
     * 测试方块2 对应的方块物品。
     *
     * <p>用 {@code registerSimpleBlockItem} 而不是手写 {@code new BlockItem(...)}，
     * 是因为这个辅助方法会自动把物品的注册名对齐方块的注册名，省得两边写错。
     * 注意物品名和方块名相同（都是 {@code test_block_2}）是正常且推荐的——它们是两个不同注册表里的键。
     */
    public static final DeferredItem<BlockItem> TEST_BLOCK_2_ITEM =
            ITEMS.registerSimpleBlockItem(TestBlock2.ID, TEST_BLOCK_2);

    /** 卷板机（加工机器，见 machine 包）。registerBlocks 会顺带注册它的 BlockItem（名字同为 rolling_machine）。 */
    public static final DeferredBlock<RollingMachineBlock> ROLLING_MACHINE =
            registerBlocks("rolling_machine", () -> new RollingMachineBlock(RollingMachineBlock.createProperties()));

    /** 工具类，禁止实例化。 */
    private ModBlocks() {}

    /**
     * 在主类构造方法里调用一次即可。
     *
     * <p>注册表必须 {@code register(modEventBus)} 才会真正生效；事件监听同理必须挂到模组总线上。
     */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModBlocks::addBlockEntityValidBlocks);
    }

    /**
     * 把「测试方块2」加进原版熔炉的方块实体类型，让它能持有 {@code FurnaceBlockEntity}。
     *
     * <p>参数顺序：目标 {@code BlockEntityType} + 要加入的方块实例。
     * 因为 {@link TestBlock2} 继承了 {@code FurnaceBlock}，满足事件对「类层级」的校验，不会抛异常。
     */
    private static void addBlockEntityValidBlocks(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.FURNACE, TEST_BLOCK_2.get());
    }
}

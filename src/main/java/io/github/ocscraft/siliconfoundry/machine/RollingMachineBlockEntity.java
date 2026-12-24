package io.github.ocscraft.siliconfoundry.machine;

import io.github.ocscraft.siliconfoundry.recipe.ModRecipes;
import io.github.ocscraft.siliconfoundry.recipe.RollingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Optional;

/**
 * 卷板机的方块实体（BlockEntity，简称 BE）。
 * 负责：存物品、存能量、存进度、每 tick 做一次加工。
 */
public class RollingMachineBlockEntity extends BlockEntity implements MenuProvider {

    // ─────────────────────── 可调参数（都写死在代码里） ───────────────────────

    /** 能量缓存上限：1,000,000 FE。 */
    public static final int ENERGY_CAPACITY = 1_000_000;

    /** 每 tick 最多从外部（电缆）接收多少 FE。 */
    public static final int MAX_RECEIVE = 10_000;

    /** 每 tick 最多允许外部抽走多少 FE。 */
    public static final int MAX_EXTRACT = 10_000;

    /** 加工时每 tick 消耗多少 FE（40 FE/t × 100 tick = 4,000 FE 一个成品）。 */
    public static final int ENERGY_PER_TICK = 40;

    /** 输入槽的编号。 */
    public static final int INPUT_SLOT = 0;
    /** 输出槽的编号。 */
    public static final int OUTPUT_SLOT = 1;

    // ───────────────────────────── 内容 ─────────────────────────────

    /** 2 格物品栏：0 输入、1 输出。只有输入槽能被放进东西。 */
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();                       // 数据变了，要存盘
        }
    };

    /** 继承 EnergyStorage，只为了加一个 setEnergy（界面同步时把服务端传来的值写回客户端）。 */
    public static class MachineEnergyStorage extends EnergyStorage {
        public MachineEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract, 0);
        }

        public void setEnergy(int value) {
            this.energy = Mth.clamp(value, 0, this.capacity);
        }
    }

    /** 1,000,000 FE 的能量存储。 */
    private final MachineEnergyStorage energy = new MachineEnergyStorage(ENERGY_CAPACITY, MAX_RECEIVE, MAX_EXTRACT);

    /** 当前配方已经加工了多少 tick（0 ~ PROCESS_TIME）。 */
    private int progress;

    public RollingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROLLING_MACHINE.get(), pos, state);
    }

    // ───────────────────────── ★ 每 tick 的加工逻辑 ★ ─────────────────────────

    /**
     * 每 tick 被调一次（20 tick = 1 秒）。
     *
     * 规则：
     *   1. 输入槽空 / 没有匹配的配方 / 输出槽放不下产物 → 进度清零；
     *   2. 电不够 40 FE → 这 tick 不加工，进度保留（来电了继续）；
     *   3. 否则：扣 40 FE、progress++；progress 到 PROCESS_TIME 就出货。
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, RollingMachineBlockEntity be) {
        if (level.isClientSide) {
            return;                             // 逻辑只在服务端跑
        }

        ItemStack input = be.inventory.getStackInSlot(INPUT_SLOT);
        if (input.isEmpty()) {
            be.progress = 0;
            return;
        }

        // 在配方手册里找：单格输入、类型 ROLLING_TYPE 的配方
        Optional<RecipeHolder<RollingRecipe>> found = level.getRecipeManager()
                .getRecipeFor(ModRecipes.ROLLING_TYPE.get(), new SingleRecipeInput(input), level);

        if (found.isEmpty() || !be.canAcceptOutput(found.get().value())) {
            be.progress = 0;
            return;
        }

        if (be.energy.getEnergyStored() < ENERGY_PER_TICK) {
            return;                             // 没电：进度不动
        }

        be.energy.extractEnergy(ENERGY_PER_TICK, false);   // false = 真的扣
        be.progress++;

        if (be.progress >= RollingRecipe.PROCESS_TIME) {
            be.progress = 0;
            RollingRecipe recipe = found.get().value();

            ItemStack out = recipe.assemble(new SingleRecipeInput(input), level.registryAccess());
            input.shrink(1);                    // 消耗 1 个输入

            ItemStack existing = be.inventory.getStackInSlot(OUTPUT_SLOT);
            if (existing.isEmpty()) {
                be.inventory.setStackInSlot(OUTPUT_SLOT, out);
            } else {
                existing.grow(out.getCount());
            }
            be.setChanged();
        }
    }

    /** 输出槽能不能接住这个配方的产物（空、或同物品且没满）。 */
    private boolean canAcceptOutput(RollingRecipe recipe) {
        ItemStack out = inventory.getStackInSlot(OUTPUT_SLOT);
        if (out.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(out, recipe.result())) {
            return false;
        }
        return out.getCount() + recipe.result().getCount() <= out.getMaxStackSize();
    }

    // ───────────────────────── getter ─────────────────────────
    public ItemStackHandler getInventory() { return inventory; }
    public MachineEnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getEnergyStored() { return energy.getEnergyStored(); }
    public int getEnergyCapacity() { return energy.getMaxEnergyStored(); }

    // 给 ContainerData 同步用的 setter（客户端界面把服务端传来的值写回本地 BE）
    void setProgressForDisplay(int value) { this.progress = value; }
    void setEnergyForDisplay(int value) { this.energy.setEnergy(value); }

    // ───────────────────────── MenuProvider ─────────────────────────
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.siliconfoundry.rolling_machine");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new RollingMachineMenu(containerId, playerInventory, this);
    }

    /** 打开界面时把 BlockPos 发给客户端，客户端就知道这个界面是哪台机器的。 */
    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.worldPosition);
    }

    // ───────────────────────── 存盘 / 读盘 ─────────────────────────
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Energy", energy.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        if (tag.contains("Energy")) {
            energy.deserializeNBT(registries, tag.get("Energy"));
        }
        progress = tag.getInt("Progress");
    }
}

package io.github.ocscraft.siliconfoundry.machine;

import io.github.ocscraft.siliconfoundry.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RollingMachineMenu extends AbstractContainerMenu {

    // 槽位编号：0=输入, 1=输出, 2..28=玩家背包 27 格, 29..37=快捷栏 9 格
    private static final int PLAYER_SLOTS_START = 2;
    private static final int HOTBAR_SLOTS_START = PLAYER_SLOTS_START + 27;

    private final RollingMachineBlockEntity blockEntity;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    /** 服务端构造：由 BlockEntity#createMenu → new RollingMachineMenu(id, inv, this) 调用 */
    public RollingMachineMenu(int containerId, Inventory playerInventory, RollingMachineBlockEntity be) {
        super(ModMenus.ROLLING_MACHINE.get(), containerId);
        this.blockEntity = be;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // 3 个要同步的 int：0=进度 1=当前能量 2=能量容量
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> be.getProgress();
                    case 1 -> be.getEnergyStored();
                    case 2 -> be.getEnergyCapacity();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> be.setProgressForDisplay(value);
                    case 1 -> be.setEnergyForDisplay(value);
                    default -> { }
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
        this.addDataSlots(this.data);

        // 机器自己的两个槽（坐标对齐原版熔炉 GUI：输入 (56,17)，输出 (116,35)）
        // ItemStackHandler 是 IItemHandler 不是 Container，所以槽位用 NeoForge 的 SlotItemHandler
        this.addSlot(new SlotItemHandler(be.getInventory(), RollingMachineBlockEntity.INPUT_SLOT, 56, 17));
        this.addSlot(new SlotItemHandler(be.getInventory(), RollingMachineBlockEntity.OUTPUT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;                   // 输出槽禁止放东西
            }
        });

        // 玩家背包 3×9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 快捷栏 1×9
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    /** 客户端构造：IContainerFactory 从网络包读出 BlockPos，再取本地的 BlockEntity。 */
    public RollingMachineMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buf.readBlockPos()));
    }

    private static RollingMachineBlockEntity getBlockEntity(Inventory playerInventory, BlockPos pos) {
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        if (be instanceof RollingMachineBlockEntity machine) {
            return machine;
        }
        throw new IllegalStateException("找不到卷板机方块实体: " + pos);
    }

    public int getProgress() { return data.get(0); }
    public int getEnergyStored() { return data.get(1); }
    public int getEnergyCapacity() { return data.get(2); }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.ROLLING_MACHINE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < PLAYER_SLOTS_START) {
            // 机器 → 玩家背包
            if (!this.moveItemStackTo(stack, PLAYER_SLOTS_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // 玩家背包 → 机器输入槽（0 号）
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
                if (index < HOTBAR_SLOTS_START) {           // 背包 ↔ 快捷栏
                    if (!this.moveItemStackTo(stack, HOTBAR_SLOTS_START, this.slots.size(), false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return copy;
    }
}

package io.github.ocscraft.siliconfoundry.client;

import io.github.ocscraft.siliconfoundry.machine.RollingMachineMenu;
import io.github.ocscraft.siliconfoundry.recipe.RollingRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 客户端「画」卷板机界面。
 * 贴图直接复用原版熔炉的 GUI（176×166）：输入槽 (56,17)、输出槽 (116,35)、进度箭头 (79,34)。
 */
public class RollingMachineScreen extends AbstractContainerScreen<RollingMachineMenu> {

    /** 原版熔炉的界面贴图 */
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");

    public RollingMachineScreen(RollingMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // 整个面板底图（原版熔炉 GUI）
        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // 进度箭头：位置 (79,34)，最大 24×16；原版熔炉的「已烧」贴图在 u=176, v=14
        int progressWidth = (int) (24.0F * this.menu.getProgress() / RollingRecipe.PROCESS_TIME);
        if (progressWidth > 0) {
            guiGraphics.blit(TEXTURE, x + 79, y + 34, 176, 14, progressWidth, 16);
        }

        // 能量条：用纯色矩形画（不需要额外贴图）。位置 (152,30)，12×52，从下往上长。
        int barX = x + 152;
        int barY = y + 30;
        int barW = 12;
        int barH = 52;
        guiGraphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF373737); // 外框
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, 0xFF1E1E1E);                 // 底色
        int energyHeight = (int) (barH * (float) this.menu.getEnergyStored() / this.menu.getEnergyCapacity());
        if (energyHeight > 0) {
            guiGraphics.fill(barX, barY + barH - energyHeight, barX + barW, barY + barH, 0xFFFFAA00);
        }
    }
}

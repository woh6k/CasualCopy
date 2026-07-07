package com.woh6k.CasualCopy.screen;

import com.woh6k.CasualCopy.blockentity.CasualSynthesizerBlockEntity;
import com.woh6k.CasualCopy.menu.CasualSynthesizerMenu;
import com.woh6k.CasualCopy.network.ModNetworking;
import com.woh6k.CasualCopy.network.ToggleSlotLockPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class CasualSynthesizerScreen extends AbstractContainerScreen<CasualSynthesizerMenu> {
    private static final int INPUT_1_X = 35;
    private static final int INPUT_1_Y = 35;
    private static final int INPUT_2_X = 70;
    private static final int INPUT_2_Y = 35;
    private static final int OUTPUT_X = 125;
    private static final int OUTPUT_Y = 46;
    private static final int CATALYST_X = 35;
    private static final int CATALYST_Y = 57;
    private static final int LOCK_SIZE = 10;
    private static final int CATALYST_ICON_SIZE = 11;

    public CasualSynthesizerScreen(CasualSynthesizerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        drawPanel(guiGraphics, x, y);

        drawSlot(guiGraphics, x + INPUT_1_X - 1, y + INPUT_1_Y - 1);
        drawSlot(guiGraphics, x + INPUT_2_X - 1, y + INPUT_2_Y - 1);
        drawSlot(guiGraphics, x + OUTPUT_X - 1, y + OUTPUT_Y - 1);
        drawSlot(guiGraphics, x + CATALYST_X - 1, y + CATALYST_Y - 1);
        drawLockButton(guiGraphics, x + INPUT_1_X + 20, y + INPUT_1_Y + 4, menu.isSlotLocked(CasualSynthesizerBlockEntity.INPUT_SLOT_1));
        drawLockButton(guiGraphics, x + INPUT_2_X + 20, y + INPUT_2_Y + 4, menu.isSlotLocked(CasualSynthesizerBlockEntity.INPUT_SLOT_2));
        drawLockButton(guiGraphics, x + CATALYST_X + 20, y + CATALYST_Y + 4, menu.isSlotLocked(CasualSynthesizerBlockEntity.CONSUMABLE_SLOT));
        drawCatalystIndicator(guiGraphics, x + CATALYST_X + 34, y + CATALYST_Y + 3);

        drawProgress(guiGraphics, x + 100, y + 48);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderGhostItems(guiGraphics);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderCatalystIndicatorTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (tryToggleLock(mouseX, mouseY, CasualSynthesizerBlockEntity.INPUT_SLOT_1, INPUT_1_X, INPUT_1_Y)) {
                return true;
            }
            if (tryToggleLock(mouseX, mouseY, CasualSynthesizerBlockEntity.INPUT_SLOT_2, INPUT_2_X, INPUT_2_Y)) {
                return true;
            }
            if (tryToggleLock(mouseX, mouseY, CasualSynthesizerBlockEntity.CONSUMABLE_SLOT, CATALYST_X, CATALYST_Y)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xE6E6E6, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xE6E6E6, false);
    }

    private void drawSlot(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 19, y + 19, 0xFF58D6FF);
        guiGraphics.fill(x, y, x + 18, y + 18, 0xFF07111F);
        guiGraphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF1B2D40);
        guiGraphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF101B28);
    }

    private void drawLockButton(GuiGraphics guiGraphics, int x, int y, boolean locked) {
        guiGraphics.fill(x, y, x + LOCK_SIZE, y + LOCK_SIZE, 0xFF0C0E12);
        guiGraphics.fill(x + 1, y + 1, x + LOCK_SIZE - 1, y + LOCK_SIZE - 1, locked ? 0xFF564326 : 0xFF273746);

        int color = locked ? 0xFFFFD36A : 0xFF9FD6FF;
        guiGraphics.fill(x + 3, y + 5, x + 8, y + 8, color);
        if (locked) {
            guiGraphics.fill(x + 3, y + 3, x + 4, y + 5, color);
            guiGraphics.fill(x + 7, y + 3, x + 8, y + 5, color);
            guiGraphics.fill(x + 4, y + 2, x + 7, y + 3, color);
        } else {
            guiGraphics.fill(x + 6, y + 2, x + 8, y + 3, color);
            guiGraphics.fill(x + 7, y + 3, x + 8, y + 5, color);
            guiGraphics.fill(x + 3, y + 4, x + 4, y + 5, color);
        }
    }

    private void drawCatalystIndicator(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + 4, y, x + 7, y + 1, 0xFFB778FF);
        guiGraphics.fill(x + 3, y + 1, x + 8, y + 2, 0xFF66D9FF);
        guiGraphics.fill(x + 2, y + 2, x + 9, y + 3, 0xFF7B5CFF);
        guiGraphics.fill(x + 1, y + 3, x + 10, y + 4, 0xFFFFD36A);
        guiGraphics.fill(x, y + 4, x + 11, y + 7, 0xFFB778FF);
        guiGraphics.fill(x + 1, y + 7, x + 10, y + 8, 0xFF7B5CFF);
        guiGraphics.fill(x + 2, y + 8, x + 9, y + 9, 0xFF66D9FF);
        guiGraphics.fill(x + 3, y + 9, x + 8, y + 10, 0xFFB778FF);
        guiGraphics.fill(x + 4, y + 10, x + 7, y + 11, 0xFFFFF4B0);

        guiGraphics.fill(x + 5, y + 3, x + 6, y + 8, 0xFFFFFFFF);
        guiGraphics.fill(x + 3, y + 5, x + 8, y + 6, 0xCCFFFFFF);
    }

    private void renderCatalystIndicatorTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int iconX = leftPos + CATALYST_X + 34;
        int iconY = topPos + CATALYST_Y + 3;
        if (mouseX >= iconX && mouseX < iconX + CATALYST_ICON_SIZE && mouseY >= iconY && mouseY < iconY + CATALYST_ICON_SIZE) {
            guiGraphics.renderTooltip(font, Component.translatable("tooltip.casual_copy.catalyst_slot"), mouseX, mouseY);
        }
    }

    private boolean tryToggleLock(double mouseX, double mouseY, int slot, int slotX, int slotY) {
        int buttonX = leftPos + slotX + 20;
        int buttonY = topPos + slotY + 4;
        if (mouseX < buttonX || mouseX >= buttonX + LOCK_SIZE || mouseY < buttonY || mouseY >= buttonY + LOCK_SIZE) {
            return false;
        }

        ModNetworking.CHANNEL.sendToServer(new ToggleSlotLockPacket(menu.getBlockEntity().getBlockPos(), slot));
        return true;
    }

    private void renderGhostItems(GuiGraphics guiGraphics) {
        renderGhostItem(guiGraphics, CasualSynthesizerBlockEntity.INPUT_SLOT_1, INPUT_1_X, INPUT_1_Y);
        renderGhostItem(guiGraphics, CasualSynthesizerBlockEntity.INPUT_SLOT_2, INPUT_2_X, INPUT_2_Y);
        renderGhostItem(guiGraphics, CasualSynthesizerBlockEntity.CONSUMABLE_SLOT, CATALYST_X, CATALYST_Y);
    }

    private void renderGhostItem(GuiGraphics guiGraphics, int slot, int x, int y) {
        if (!menu.isSlotLocked(slot) || menu.getSlot(slot).hasItem()) {
            return;
        }

        int itemId = menu.getLockedItemId(slot);
        if (itemId < 0) {
            return;
        }

        ItemStack ghostStack = new ItemStack(BuiltInRegistries.ITEM.byId(itemId));
        if (ghostStack.isEmpty()) {
            return;
        }

        int drawX = leftPos + x;
        int drawY = topPos + y;
        guiGraphics.renderFakeItem(ghostStack, drawX, drawY);
        guiGraphics.fill(drawX, drawY, drawX + 16, drawY + 16, 0x7707111F);
        guiGraphics.fill(drawX, drawY, drawX + 16, drawY + 1, 0x5566D9FF);
        guiGraphics.fill(drawX, drawY + 15, drawX + 16, drawY + 16, 0x5566D9FF);
    }

    private void drawPanel(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF06101C);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF14304A);
        guiGraphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF0A1422);

        for (int row = 0; row < imageHeight - 6; row++) {
            int shade = row < 80 ? 0xFF0D1D31 : 0xFF0A101A;
            guiGraphics.fill(x + 4, y + 4 + row, x + imageWidth - 4, y + 5 + row, shade);
        }

        drawStars(guiGraphics, x, y);
        drawTechFrame(guiGraphics, x + 7, y + 17, imageWidth - 14, 59);
        drawTechFrame(guiGraphics, x + 7, y + 83, imageWidth - 14, 76);

        guiGraphics.fill(x + 16, y + 24, x + 160, y + 25, 0x664CD8FF);
        guiGraphics.fill(x + 16, y + 77, x + 160, y + 78, 0x553061AA);
        guiGraphics.fill(x + 18, y + 92, x + 158, y + 93, 0x334CD8FF);

        drawNode(guiGraphics, x + 14, y + 22, 0xFFFFD36A);
        drawNode(guiGraphics, x + 158, y + 22, 0xFF66D9FF);
        drawNode(guiGraphics, x + 14, y + 154, 0xFF66D9FF);
        drawNode(guiGraphics, x + 158, y + 154, 0xFFFFD36A);
    }

    private void drawStars(GuiGraphics guiGraphics, int x, int y) {
        int[][] stars = {
                {21, 30}, {29, 61}, {49, 24}, {78, 68}, {92, 28}, {111, 37}, {143, 62},
                {154, 34}, {22, 104}, {40, 139}, {69, 95}, {101, 150}, {129, 105}, {151, 135}
        };

        for (int[] star : stars) {
            guiGraphics.fill(x + star[0], y + star[1], x + star[0] + 1, y + star[1] + 1, 0xAA9FE8FF);
        }
        guiGraphics.fill(x + 116, y + 61, x + 118, y + 63, 0x99D7B4FF);
        guiGraphics.fill(x + 87, y + 118, x + 89, y + 119, 0x88FFD36A);
    }

    private void drawTechFrame(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + width, y + height, 0xAA07111F);
        guiGraphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xCC102238);
        guiGraphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, 0xDD0A1422);

        guiGraphics.fill(x, y, x + 18, y + 1, 0xFF66D9FF);
        guiGraphics.fill(x, y, x + 1, y + 18, 0xFF66D9FF);
        guiGraphics.fill(x + width - 18, y, x + width, y + 1, 0xFFB778FF);
        guiGraphics.fill(x + width - 1, y, x + width, y + 18, 0xFFB778FF);
        guiGraphics.fill(x, y + height - 1, x + 18, y + height, 0xFFB778FF);
        guiGraphics.fill(x, y + height - 18, x + 1, y + height, 0xFFB778FF);
        guiGraphics.fill(x + width - 18, y + height - 1, x + width, y + height, 0xFFFFD36A);
        guiGraphics.fill(x + width - 1, y + height - 18, x + width, y + height, 0xFFFFD36A);
    }

    private void drawNode(GuiGraphics guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x, y + 1, x + 3, y + 2, color);
        guiGraphics.fill(x + 1, y, x + 2, y + 3, color);
    }

    private void drawProgress(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 23, y + 9, 0xFF58D6FF);
        guiGraphics.fill(x, y, x + 22, y + 8, 0xFF07111F);
        guiGraphics.fill(x + 1, y + 1, x + 21, y + 7, 0xFF2D2250);
        guiGraphics.fill(x + 1, y + 1, x + 1 + menu.getScaledProgress(20), y + 7, 0xFFB778FF);
        guiGraphics.fill(x + 1, y + 1, x + 1 + menu.getScaledProgress(20), y + 3, 0xFF66D9FF);
    }
}

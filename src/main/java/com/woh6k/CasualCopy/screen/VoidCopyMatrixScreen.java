package com.woh6k.CasualCopy.screen;

import com.woh6k.CasualCopy.blockentity.VoidCopyMatrixBlockEntity;
import com.woh6k.CasualCopy.menu.VoidCopyMatrixMenu;
import com.woh6k.CasualCopy.network.CycleVoidCopyControlModePacket;
import com.woh6k.CasualCopy.network.ModNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VoidCopyMatrixScreen extends AbstractContainerScreen<VoidCopyMatrixMenu> {
    private static final int UPGRADE_X = 22;
    private static final int UPGRADE_Y = 46;
    private static final int INPUT_X = 66;
    private static final int INPUT_Y = 35;
    private static final int CATALYST_X = 66;
    private static final int CATALYST_Y = 58;
    private static final int OUTPUT_X = 144;
    private static final int OUTPUT_Y = 46;
    private static final int CATALYST_ICON_SIZE = 11;
    private static final int SAMPLE_ICON_SIZE = 11;
    private static final int CONTROL_BUTTON_X = 173;
    private static final int CONTROL_BUTTON_Y = 18;
    private static final int CONTROL_BUTTON_SIZE = 14;

    public VoidCopyMatrixScreen(VoidCopyMatrixMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 198;
        imageHeight = 166;
        inventoryLabelX = 30;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        drawPanel(guiGraphics, x, y);

        drawSlot(guiGraphics, x + INPUT_X - 1, y + INPUT_Y - 1);
        drawSlot(guiGraphics, x + CATALYST_X - 1, y + CATALYST_Y - 1);
        drawSlot(guiGraphics, x + OUTPUT_X - 1, y + OUTPUT_Y - 1);
        drawSlot(guiGraphics, x + UPGRADE_X - 1, y + UPGRADE_Y - 1);
        drawUpgradeIndicator(guiGraphics, x + UPGRADE_X + 4, y + UPGRADE_Y - 13);
        drawSampleIndicator(guiGraphics, x + INPUT_X + 24, y + INPUT_Y + 3);
        drawCatalystIndicator(guiGraphics, x + CATALYST_X + 24, y + CATALYST_Y + 3);
        drawProgress(guiGraphics, x + 98, y + 50);
        drawControlButton(guiGraphics, x + CONTROL_BUTTON_X, y + CONTROL_BUTTON_Y);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderSampleIndicatorTooltip(guiGraphics, mouseX, mouseY);
        renderCatalystIndicatorTooltip(guiGraphics, mouseX, mouseY);
        renderControlButtonTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInControlButton(mouseX, mouseY)) {
            ModNetworking.CHANNEL.sendToServer(new CycleVoidCopyControlModePacket(menu.getBlockEntity().getBlockPos()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xE6E6E6, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xE6E6E6, false);

        Component status = Component.translatable(menu.getStatus().getTranslationKey());
        drawFittedString(guiGraphics, status, 94, 23, 70, 0xFFD7E8FF);

        Component mode = Component.translatable(menu.isFreeMode()
                ? "label.casual_copy.void_copy_matrix.free_mode"
                : "label.casual_copy.void_copy_matrix.safe_mode");
        drawFittedString(guiGraphics, mode, 153, 69, 38, menu.isFreeMode() ? 0xFFFFD36A : 0xFF66D9FF);
    }

    private void drawPanel(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF050812);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF1A2240);
        guiGraphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF08101E);

        for (int row = 0; row < imageHeight - 6; row++) {
            int shade = row < 80 ? 0xFF0C1830 : 0xFF070C18;
            guiGraphics.fill(x + 4, y + 4 + row, x + imageWidth - 4, y + 5 + row, shade);
        }

        drawStars(guiGraphics, x, y);
        drawTechFrame(guiGraphics, x + 7, y + 17, imageWidth - 14, 59);
        drawTechFrame(guiGraphics, x + 7, y + 83, imageWidth - 14, 76);
        guiGraphics.fill(x + 55, y + 23, x + 56, y + 72, 0x774CD8FF);
        drawNode(guiGraphics, x + 14, y + 22, 0xFFB778FF);
        drawNode(guiGraphics, x + 158, y + 22, 0xFFFFD36A);
        drawNode(guiGraphics, x + 14, y + 154, 0xFF66D9FF);
        drawNode(guiGraphics, x + 158, y + 154, 0xFFB778FF);
    }

    private void drawSlot(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 19, y + 19, 0xFFB778FF);
        guiGraphics.fill(x, y, x + 18, y + 18, 0xFF07111F);
        guiGraphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF1B2D40);
        guiGraphics.fill(x + 2, y + 2, x + 16, y + 16, 0xFF101B28);
    }

    private void drawProgress(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 35, y + 10, 0xFF66D9FF);
        guiGraphics.fill(x, y, x + 34, y + 9, 0xFF07111F);
        guiGraphics.fill(x + 1, y + 1, x + 33, y + 8, 0xFF25194B);
        int width = menu.getScaledProgress(32);
        guiGraphics.fill(x + 1, y + 1, x + 1 + width, y + 8, 0xFF7B5CFF);
        guiGraphics.fill(x + 1, y + 1, x + 1 + width, y + 3, 0xFFFFD36A);
    }

    private void drawCatalystIndicator(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + 4, y, x + 7, y + 1, 0xFFB778FF);
        guiGraphics.fill(x + 2, y + 2, x + 9, y + 3, 0xFF66D9FF);
        guiGraphics.fill(x, y + 4, x + 11, y + 7, 0xFFFFD36A);
        guiGraphics.fill(x + 2, y + 8, x + 9, y + 9, 0xFF66D9FF);
        guiGraphics.fill(x + 4, y + 10, x + 7, y + 11, 0xFFB778FF);
        guiGraphics.fill(x + 5, y + 3, x + 6, y + 8, 0xFFFFFFFF);
        guiGraphics.fill(x + 3, y + 5, x + 8, y + 6, 0xCCFFFFFF);
    }

    private void drawUpgradeIndicator(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + 1, y, x + 9, y + 1, 0xFF66D9FF);
        guiGraphics.fill(x, y + 1, x + 10, y + 3, 0xFF1B2D40);
        guiGraphics.fill(x + 1, y + 3, x + 9, y + 4, 0xFFB778FF);
        guiGraphics.fill(x + 2, y + 4, x + 8, y + 5, 0xFFFFD36A);
        guiGraphics.fill(x + 3, y + 5, x + 7, y + 6, 0xFF66D9FF);
    }

    private void drawSampleIndicator(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + 2, y, x + 9, y + 1, 0xFF66D9FF);
        guiGraphics.fill(x + 1, y + 1, x + 10, y + 2, 0xFF254A72);
        guiGraphics.fill(x, y + 2, x + 11, y + 9, 0xFF132238);
        guiGraphics.fill(x + 1, y + 3, x + 10, y + 8, 0xFF0A1422);
        guiGraphics.fill(x + 2, y + 4, x + 9, y + 5, 0xFFB778FF);
        guiGraphics.fill(x + 3, y + 6, x + 8, y + 7, 0xFFFFD36A);
        guiGraphics.fill(x + 4, y + 9, x + 7, y + 10, 0xFF66D9FF);
        guiGraphics.fill(x + 5, y + 10, x + 6, y + 11, 0xCCFFFFFF);
    }

    private void drawControlButton(GuiGraphics guiGraphics, int x, int y) {
        boolean powered = menu.isPowered();
        guiGraphics.fill(x, y, x + CONTROL_BUTTON_SIZE, y + CONTROL_BUTTON_SIZE, 0xFF0C0E12);
        guiGraphics.fill(x + 1, y + 1, x + CONTROL_BUTTON_SIZE - 1, y + CONTROL_BUTTON_SIZE - 1, powered ? 0xFF382820 : 0xFF132238);
        guiGraphics.fill(x + 2, y + 2, x + CONTROL_BUTTON_SIZE - 2, y + CONTROL_BUTTON_SIZE - 2, 0xFF07111F);

        VoidCopyMatrixBlockEntity.CopyControlMode mode = menu.getControlMode();
        if (mode == VoidCopyMatrixBlockEntity.CopyControlMode.ALWAYS) {
            int color = powered ? 0xFF7DFF72 : 0xFF44E05F;
            guiGraphics.fill(x + 5, y + 3, x + 9, y + 4, color);
            guiGraphics.fill(x + 4, y + 4, x + 10, y + 10, color);
            guiGraphics.fill(x + 5, y + 10, x + 9, y + 11, color);
            guiGraphics.fill(x + 6, y + 5, x + 8, y + 9, 0xCCFFFFFF);
        } else {
            ItemStack icon = new ItemStack(mode == VoidCopyMatrixBlockEntity.CopyControlMode.REDSTONE_PULSE ? Items.REDSTONE_TORCH : Items.REDSTONE);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
            guiGraphics.pose().scale(0.75F, 0.75F, 1.0F);
            guiGraphics.renderFakeItem(icon, (int) ((x + 1) / 0.75F), (int) ((y + 1) / 0.75F));
            guiGraphics.pose().popPose();
        }
    }

    private void renderCatalystIndicatorTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int iconX = leftPos + CATALYST_X + 24;
        int iconY = topPos + CATALYST_Y + 3;
        if (mouseX >= iconX && mouseX < iconX + CATALYST_ICON_SIZE && mouseY >= iconY && mouseY < iconY + CATALYST_ICON_SIZE) {
            guiGraphics.renderTooltip(font, Component.translatable("tooltip.casual_copy.catalyst_slot"), mouseX, mouseY);
        }
    }

    private void renderSampleIndicatorTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int iconX = leftPos + INPUT_X + 24;
        int iconY = topPos + INPUT_Y + 3;
        if (mouseX >= iconX && mouseX < iconX + SAMPLE_ICON_SIZE && mouseY >= iconY && mouseY < iconY + SAMPLE_ICON_SIZE) {
            guiGraphics.renderTooltip(font, Component.translatable("tooltip.casual_copy.void_copy_matrix.sample_slot"), mouseX, mouseY);
        }
    }

    private void renderControlButtonTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isInControlButton(mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.getControlMode().getTranslationKey()), mouseX, mouseY);
        }
    }

    private boolean isInControlButton(double mouseX, double mouseY) {
        int buttonX = leftPos + CONTROL_BUTTON_X;
        int buttonY = topPos + CONTROL_BUTTON_Y;
        return mouseX >= buttonX && mouseX < buttonX + CONTROL_BUTTON_SIZE && mouseY >= buttonY && mouseY < buttonY + CONTROL_BUTTON_SIZE;
    }

    private void drawStars(GuiGraphics guiGraphics, int x, int y) {
        int[][] stars = {
                {21, 30}, {31, 63}, {52, 25}, {79, 66}, {96, 31}, {118, 38}, {146, 62},
                {155, 34}, {24, 104}, {43, 139}, {72, 95}, {105, 150}, {132, 105}, {153, 135}
        };
        for (int[] star : stars) {
            guiGraphics.fill(x + star[0], y + star[1], x + star[0] + 1, y + star[1] + 1, 0xAA9FE8FF);
        }
        guiGraphics.fill(x + 88, y + 58, x + 90, y + 60, 0x99FFD36A);
    }

    private void drawTechFrame(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + width, y + height, 0xAA07111F);
        guiGraphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xCC102238);
        guiGraphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, 0xDD0A1422);

        guiGraphics.fill(x, y, x + 18, y + 1, 0xFF66D9FF);
        guiGraphics.fill(x, y, x + 1, y + 18, 0xFF66D9FF);
        guiGraphics.fill(x + width - 18, y, x + width, y + 1, 0xFFB778FF);
        guiGraphics.fill(x + width - 1, y, x + width, y + 18, 0xFFB778FF);
        guiGraphics.fill(x + width - 18, y + height - 1, x + width, y + height, 0xFFFFD36A);
        guiGraphics.fill(x + width - 1, y + height - 18, x + width, y + height, 0xFFFFD36A);
    }

    private void drawNode(GuiGraphics guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x, y + 1, x + 3, y + 2, color);
        guiGraphics.fill(x + 1, y, x + 2, y + 3, color);
    }

    private void drawFittedString(GuiGraphics guiGraphics, Component text, int x, int y, int maxWidth, int color) {
        int textWidth = font.width(text);
        float scale = textWidth <= maxWidth ? 1.0F : maxWidth / (float) textWidth;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.drawString(font, text, (int) (x / scale), (int) (y / scale), color, false);
        guiGraphics.pose().popPose();
    }
}

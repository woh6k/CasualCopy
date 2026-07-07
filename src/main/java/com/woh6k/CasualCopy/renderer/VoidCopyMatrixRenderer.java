package com.woh6k.CasualCopy.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.woh6k.CasualCopy.blockentity.VoidCopyMatrixBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class VoidCopyMatrixRenderer implements BlockEntityRenderer<VoidCopyMatrixBlockEntity> {
    public VoidCopyMatrixRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(VoidCopyMatrixBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!blockEntity.isCopyingForEffects()) {
            return;
        }

        ItemStack stack = blockEntity.getRenderedInputItem();
        if (stack.isEmpty() || blockEntity.getLevel() == null) {
            return;
        }

        float age = blockEntity.getLevel().getGameTime() + partialTick;
        float bob = (float) Math.sin(age * 0.12F) * 0.08F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 2.12D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(18.0F));
        poseStack.scale(0.65F, 0.65F, 0.65F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, packedOverlay, poseStack, bufferSource, blockEntity.getLevel(), 0);
        poseStack.popPose();
    }
}

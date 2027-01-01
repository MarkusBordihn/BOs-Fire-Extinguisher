/*
 * Copyright 2026 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.fireextinguisher.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.markusbordihn.fireextinguisher.block.FireCabinetBlock;
import de.markusbordihn.fireextinguisher.block.entity.FireCabinetBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class FireCabinetRenderer implements BlockEntityRenderer<FireCabinetBlockEntity> {

  public static final float ITEM_CENTER_X = 8 / 16F;
  public static final float ITEM_CENTER_Y = 8 / 16F;
  public static final float ITEM_CENTER_Z = 12.5F / 16F;
  public static final float ITEM_SCALE = 0.5F;

  private final ItemRenderer itemRenderer;

  public FireCabinetRenderer(BlockEntityRendererProvider.Context context) {
    this.itemRenderer = context.getItemRenderer();
  }

  @Override
  public void render(
      FireCabinetBlockEntity fireCabinet,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay) {
    ItemStack itemStack = fireCabinet.getContents().item();
    if (itemStack.isEmpty()) {
      return;
    }

    Direction facing = fireCabinet.getBlockState().getValue(FireCabinetBlock.FACING);
    int frontLight =
        LevelRenderer.getLightColor(
            fireCabinet.getLevel(), fireCabinet.getBlockPos().relative(facing));
    poseStack.pushPose();
    poseStack.translate(0.5F, 0.5F, 0.5F);
    poseStack.mulPose(Axis.YP.rotationDegrees(Direction.NORTH.toYRot() - facing.toYRot()));
    poseStack.translate(ITEM_CENTER_X - 0.5F, ITEM_CENTER_Y - 0.5F, ITEM_CENTER_Z - 0.5F);
    poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
    this.itemRenderer.renderStatic(
        itemStack,
        ItemDisplayContext.FIXED,
        frontLight,
        packedOverlay,
        poseStack,
        bufferSource,
        fireCabinet.getLevel(),
        (int) fireCabinet.getBlockPos().asLong());
    poseStack.popPose();
  }
}

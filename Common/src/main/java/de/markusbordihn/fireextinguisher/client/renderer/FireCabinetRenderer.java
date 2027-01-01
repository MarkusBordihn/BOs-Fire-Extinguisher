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
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class FireCabinetRenderer
    implements BlockEntityRenderer<FireCabinetBlockEntity, FireCabinetRenderState> {

  public static final float ITEM_CENTER_X = 8 / 16F;
  public static final float ITEM_CENTER_Y = 8 / 16F;
  public static final float ITEM_CENTER_Z = 12.5F / 16F;
  public static final float ITEM_SCALE = 0.5F;

  private final ItemModelResolver itemModelResolver;

  public FireCabinetRenderer(BlockEntityRendererProvider.Context context) {
    this.itemModelResolver = context.itemModelResolver();
  }

  @Override
  public FireCabinetRenderState createRenderState() {
    return new FireCabinetRenderState();
  }

  @Override
  public void extractRenderState(
      FireCabinetBlockEntity fireCabinet,
      FireCabinetRenderState renderState,
      float partialTick,
      Vec3 cameraPosition,
      ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
    BlockEntityRenderer.super.extractRenderState(
        fireCabinet, renderState, partialTick, cameraPosition, crumblingOverlay);
    Direction facing = renderState.blockState.getValue(FireCabinetBlock.FACING);
    renderState.frontLight =
        LevelRenderer.getLightColor(
            fireCabinet.getLevel(), renderState.blockPos.relative(facing));
    this.itemModelResolver.updateForTopItem(
        renderState.item,
        fireCabinet.getContents().item(),
        ItemDisplayContext.FIXED,
        fireCabinet.getLevel(),
        null,
        (int) renderState.blockPos.asLong());
  }

  @Override
  public void submit(
      FireCabinetRenderState renderState,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      CameraRenderState cameraRenderState) {
    if (renderState.item.isEmpty()) {
      return;
    }

    Direction facing = renderState.blockState.getValue(FireCabinetBlock.FACING);
    poseStack.pushPose();
    poseStack.translate(0.5F, 0.5F, 0.5F);
    poseStack.mulPose(Axis.YP.rotationDegrees(Direction.NORTH.toYRot() - facing.toYRot()));
    poseStack.translate(ITEM_CENTER_X - 0.5F, ITEM_CENTER_Y - 0.5F, ITEM_CENTER_Z - 0.5F);
    poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
    renderState.item.submit(
        poseStack, submitNodeCollector, renderState.frontLight, OverlayTexture.NO_OVERLAY, 0);
    poseStack.popPose();
  }
}

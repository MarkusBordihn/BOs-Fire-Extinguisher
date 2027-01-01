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
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FireHoseHandRenderer {

  private static final float AIM_TICKS = 4.0F;
  private static final float NOZZLE_SCALE = 0.65F;
  private static final Vector3f CARRIED_POSITION = new Vector3f(0.34F, -0.4F, -0.95F);
  private static final Vector3f AIMED_POSITION = new Vector3f(0.3F, -0.42F, -0.9F);
  private static final float CARRIED_PITCH = 45.0F;
  private static final float AIMED_PITCH = 4.0F;
  private static final float CARRIED_YAW = 25.0F;
  private static final float AIMED_YAW = 12.0F;
  private static final float EQUIP_DROP = 0.6F;
  private static final float SWING_PUSH = 0.15F;
  private static final Vector3f GRIP_IN_NOZZLE = new Vector3f(0, -1 / 16F, 1.4F / 16F);
  private static final Vector3f CARRIED_HANDLE_IN_NOZZLE =
      new Vector3f(0, 6.9F / 16F, -3.9F / 16F);
  private static final Vector3f AIMED_HANDLE_IN_NOZZLE = new Vector3f(0, 6 / 16F, 0.8F / 16F);
  private static final Vector3f TRIGGER_ELBOW = new Vector3f(0.6F, -1.1F, -0.45F);
  private static final Vector3f HANDLE_ELBOW = new Vector3f(-0.45F, -0.95F, -0.35F);
  private static final float ARM_THICKNESS = 0.62F;
  private static final float ARM_LENGTH = 0.8F;
  private static final float ARM_CENTER_X = 1 / 16F;
  private static final float PALM_Y = 10.2F / 16F;

  private static float aimProgress;
  private static float lastAimTime;

  private FireHoseHandRenderer() {}

  public static boolean render(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      float partialTick,
      AbstractClientPlayer player,
      InteractionHand hand,
      ItemStack itemStack,
      float swingProgress,
      float equipProgress) {
    ItemStack otherItemStack =
        hand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
    if (!FireHosePose.isNozzle(player, itemStack)) {
      return itemStack.isEmpty() && FireHosePose.isNozzle(player, otherItemStack);
    }

    updateAim(player, itemStack, partialTick);
    HumanoidArm arm = FireHosePose.getArm(player, hand);
    boolean isLeftArm = arm == HumanoidArm.LEFT;
    float side = FireHosePose.getSide(arm);
    poseStack.pushPose();
    poseStack.translate(
        0, -EQUIP_DROP * equipProgress, -SWING_PUSH * Mth.sin(swingProgress * Mth.PI));

    PoseStack nozzlePose = getNozzlePose(side);
    if (!player.isInvisible()) {
      renderArm(
          poseStack,
          bufferSource,
          packedLight,
          player,
          arm,
          nozzlePose.last().pose().transformPosition(new Vector3f(GRIP_IN_NOZZLE)),
          new Vector3f(TRIGGER_ELBOW).mul(side, 1, 1));
      if (otherItemStack.isEmpty()) {
        Vector3f handle =
            new Vector3f(CARRIED_HANDLE_IN_NOZZLE).lerp(AIMED_HANDLE_IN_NOZZLE, aimProgress);
        renderArm(
            poseStack,
            bufferSource,
            packedLight,
            player,
            arm.getOpposite(),
            nozzlePose.last().pose().transformPosition(handle),
            new Vector3f(HANDLE_ELBOW).mul(side, 1, 1));
      }
    }

    poseStack.mulPoseMatrix(nozzlePose.last().pose());
    poseStack.last().normal().mul(nozzlePose.last().normal());
    Minecraft.getInstance()
        .getEntityRenderDispatcher()
        .getItemInHandRenderer()
        .renderItem(
            player,
            itemStack,
            isLeftArm
                ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
            isLeftArm,
            poseStack,
            bufferSource,
            packedLight);
    poseStack.popPose();
    return true;
  }

  static PoseStack getNozzlePose(float side) {
    Vector3f position = new Vector3f(CARRIED_POSITION).lerp(AIMED_POSITION, aimProgress);
    PoseStack poseStack = new PoseStack();
    poseStack.translate(side * position.x, position.y, position.z);
    poseStack.mulPose(Axis.YP.rotationDegrees(side * Mth.lerp(aimProgress, CARRIED_YAW, AIMED_YAW)));
    poseStack.mulPose(
        Axis.XP.rotationDegrees(Mth.lerp(aimProgress, CARRIED_PITCH, AIMED_PITCH)));
    poseStack.scale(NOZZLE_SCALE, NOZZLE_SCALE, NOZZLE_SCALE);
    return poseStack;
  }

  private static void updateAim(
      AbstractClientPlayer player, ItemStack itemStack, float partialTick) {
    float time = player.tickCount + partialTick;
    float step = Mth.clamp((time - lastAimTime) / AIM_TICKS, 0, 1);
    lastAimTime = time;
    aimProgress =
        Mth.approach(aimProgress, FireHosePose.isAimed(player, itemStack) ? 1 : 0, step);
  }

  private static void renderArm(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      AbstractClientPlayer player,
      HumanoidArm arm,
      Vector3f palmPosition,
      Vector3f elbowPosition) {
    if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player)
        instanceof PlayerRenderer playerRenderer)) {
      return;
    }

    boolean isRightArm = arm == HumanoidArm.RIGHT;
    PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();
    ModelPart armPart = isRightArm ? model.rightArm : model.leftArm;
    ModelPart sleevePart = isRightArm ? model.rightSleeve : model.leftSleeve;
    armPart.loadPose(PartPose.ZERO);
    armPart.visible = true;
    sleevePart.loadPose(PartPose.ZERO);
    sleevePart.visible =
        player.isModelPartShown(
            isRightArm ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);

    poseStack.pushPose();
    poseStack.translate(palmPosition.x, palmPosition.y, palmPosition.z);
    poseStack.mulPose(
        new Quaternionf()
            .rotationTo(new Vector3f(0, 1, 0), new Vector3f(palmPosition).sub(elbowPosition)));
    poseStack.scale(ARM_THICKNESS, ARM_LENGTH, ARM_THICKNESS);
    poseStack.translate(FireHosePose.getSide(arm) * ARM_CENTER_X, -PALM_Y, 0);
    ResourceLocation skin = player.getSkinTextureLocation();
    armPart.render(
        poseStack,
        bufferSource.getBuffer(RenderType.entitySolid(skin)),
        packedLight,
        OverlayTexture.NO_OVERLAY);
    sleevePart.render(
        poseStack,
        bufferSource.getBuffer(RenderType.entityTranslucent(skin)),
        packedLight,
        OverlayTexture.NO_OVERLAY);
    poseStack.popPose();
  }
}

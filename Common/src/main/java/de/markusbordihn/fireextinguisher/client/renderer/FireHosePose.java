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
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FireHosePose {

  static final Vector3f HOSE_END_IN_NOZZLE = new Vector3f(0, 3 / 16F, 5.8F / 16F);
  private static final Vector3f TIP_IN_NOZZLE = new Vector3f(0, 3 / 16F, -8 / 16F);

  private static final float PIXEL = 1 / 16F;
  private static final float SHOULDER_X = 5.0F;
  private static final float SHOULDER_Y = 2.0F;
  private static final float CROUCHING_SHOULDER_Y = 5.2F;
  private static final float CROUCHING_ARM_ANGLE = 0.4F;
  private static final double CROUCHING_OFFSET_Y = -0.125;
  private static final float PLAYER_SCALE = 0.9375F;
  private static final float MODEL_ORIGIN_Y = -1.501F;
  private static final float SLIM_HAND_OFFSET = 0.5F;
  private static final float TRIGGER_ARM_X_ANGLE = -0.8F;
  private static final float TRIGGER_ARM_Y_ANGLE = -0.45F;
  private static final float LOWEST_AIMED_PITCH = 0.4F;
  private static final float CARRIED_PITCH_FOLLOWING_HEAD = 0.25F;
  private static final Vector3f CARRIED_HANDLE_IN_ARM = new Vector3f(-0.36F, 2.6F, -4.68F);
  private static final Vector3f AIMED_HANDLE_IN_ARM = new Vector3f(-1.24F, 5.32F, -4.49F);

  private FireHosePose() {}

  public static boolean isSeenInFirstPerson(Player player) {
    Minecraft minecraft = Minecraft.getInstance();
    Camera camera = minecraft.gameRenderer.mainCamera();
    return player == minecraft.player && player == camera.entity() && !camera.isDetached();
  }

  public static boolean isNozzle(LivingEntity holder, ItemStack itemStack) {
    return FireHoseItem.getConnection(itemStack)
        .filter(connection -> connection.playerId().equals(holder.getUUID()))
        .isPresent();
  }

  public static boolean isNozzleInArm(LivingEntity holder, HumanoidArm arm) {
    return isNozzle(holder, holder.getItemHeldByArm(arm));
  }

  public static boolean isHandleHeldByArm(LivingEntity holder, HumanoidArm arm) {
    return holder.getItemHeldByArm(arm).isEmpty() && isNozzleInArm(holder, arm.getOpposite());
  }

  static boolean isAimed(LivingEntity holder, ItemStack itemStack) {
    return holder.isUsingItem() && holder.getUseItem() == itemStack;
  }

  static HumanoidArm getArm(LivingEntity holder, InteractionHand hand) {
    return hand == InteractionHand.MAIN_HAND
        ? holder.getMainArm()
        : holder.getMainArm().getOpposite();
  }

  private static boolean isAimed(HumanoidRenderState renderState, HumanoidArm arm) {
    boolean isMainArm = arm == renderState.mainArm;
    return renderState.isUsingItem
        && isMainArm == (renderState.useItemHand == InteractionHand.MAIN_HAND);
  }

  public static void poseArms(
      HumanoidModel<?> model, HumanoidRenderState renderState, HumanoidArm triggerArm) {
    float side = getSide(triggerArm);
    boolean isRightArm = triggerArm == HumanoidArm.RIGHT;
    ModelPart triggerArmPart = isRightArm ? model.rightArm : model.leftArm;
    boolean isAimed = isAimed(renderState, triggerArm);
    Quaternionf triggerRotation =
        getTriggerArmRotation(side, isAimed, model.head.xRot, model.head.yRot);
    Vector3f triggerAngles = triggerRotation.getEulerAnglesZYX(new Vector3f());
    triggerArmPart.setRotation(triggerAngles.x, triggerAngles.y, triggerAngles.z);

    if (!renderState.getUseItemStackForArm(triggerArm.getOpposite()).isEmpty()) {
      return;
    }

    Vector3f handleFromOtherShoulder =
        new Vector3f(isAimed ? AIMED_HANDLE_IN_ARM : CARRIED_HANDLE_IN_ARM)
            .mul(side, 1, 1)
            .rotate(triggerRotation)
            .sub(2 * side * SHOULDER_X, 0, 0);
    ModelPart handleArmPart = isRightArm ? model.leftArm : model.rightArm;
    handleArmPart.setRotation(
        (float) -Math.acos(handleFromOtherShoulder.y / handleFromOtherShoulder.length()),
        (float) Mth.atan2(-handleFromOtherShoulder.x, -handleFromOtherShoulder.z),
        0);
  }

  static Matrix4f getThirdPersonNozzlePose(
      Minecraft minecraft, Player player, InteractionHand hand, float partialTick) {
    HumanoidArm arm = getArm(player, hand);
    boolean isLeftArm = arm == HumanoidArm.LEFT;
    float side = getSide(arm);
    float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
    float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
    float headPitch = player.getViewXRot(partialTick);
    float age = player.tickCount + partialTick;
    boolean isCrouching = player.isCrouching();
    Vector3f armAngles =
        getTriggerArmRotation(
                side,
                isAimed(player, player.getItemInHand(hand)),
                headPitch * Mth.DEG_TO_RAD,
                (headYaw - bodyYaw) * Mth.DEG_TO_RAD)
            .getEulerAnglesZYX(new Vector3f());
    armAngles.x += (isCrouching ? CROUCHING_ARM_ANGLE : 0) + side * Mth.sin(age * 0.067F) * 0.05F;
    armAngles.z += side * (Mth.cos(age * 0.09F) * 0.05F + 0.05F);

    float playerScale = player.getScale();
    PoseStack poseStack = new PoseStack();
    poseStack.scale(playerScale, playerScale, playerScale);
    poseStack.translate(0, isCrouching ? CROUCHING_OFFSET_Y : 0, 0);
    poseStack.rotateDegrees(Axis.YP, 180 - bodyYaw);
    poseStack.scale(-PLAYER_SCALE, -PLAYER_SCALE, PLAYER_SCALE);
    poseStack.translate(0, MODEL_ORIGIN_Y, 0);
    poseStack.translate(
        -side * (SHOULDER_X - (isSlim(player) ? SLIM_HAND_OFFSET : 0)) * PIXEL,
        (isCrouching ? CROUCHING_SHOULDER_Y : SHOULDER_Y) * PIXEL,
        0);
    poseStack.rotate(new Quaternionf().rotationZYX(armAngles.z, armAngles.y, armAngles.x));
    poseStack.rotateDegrees(Axis.XP, -90);
    poseStack.rotateDegrees(Axis.YP, 180);
    poseStack.translate(side * PIXEL, 0.125F, -0.625F);
    ItemDisplayContext displayContext =
        isLeftArm
            ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND
            : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    ItemStackRenderState itemRenderState = new ItemStackRenderState();
    minecraft
        .getItemModelResolver()
        .updateForLiving(
            itemRenderState, player.getItemInHand(hand), displayContext, player);
    return applyDisplayTransform(itemRenderState, poseStack);
  }

  private static Matrix4f applyDisplayTransform(
      ItemStackRenderState itemRenderState, PoseStack poseStack) {
    SubmitNodeStorage submittedNodes = new SubmitNodeStorage();
    itemRenderState.submit(
        poseStack,
        submittedNodes,
        LightCoordsUtil.FULL_BRIGHT,
        OverlayTexture.NO_OVERLAY,
        0);
    List<Matrix4f> itemPoses = new ArrayList<>();
    submittedNodes.drainPhases(
        renderPhase ->
            renderPhase.sortInto(
                (submitNode, isStrictlyOrdered) -> {
                  if (submitNode instanceof ItemFeatureRenderer.Submit itemSubmit) {
                    itemPoses.add(itemSubmit.pose().pose());
                  }
                }));
    return itemPoses.isEmpty()
        ? poseStack.last().pose()
        : itemPoses.getFirst().translate(0.5F, 0.5F, 0.5F, new Matrix4f());
  }

  public static Vec3 getThirdPersonNozzleTip(Player player) {
    Vector3f tipOffset =
        getThirdPersonNozzlePose(
                Minecraft.getInstance(), player, player.getUsedItemHand(), 1.0F)
            .transformPosition(new Vector3f(TIP_IN_NOZZLE));
    return player.position().add(tipOffset.x, tipOffset.y, tipOffset.z);
  }

  static float getSide(HumanoidArm arm) {
    return arm == HumanoidArm.RIGHT ? 1 : -1;
  }

  private static Quaternionf getTriggerArmRotation(
      float side, boolean isAimed, float headPitch, float headYaw) {
    float pitchInFrontOfBody =
        isAimed
            ? Math.min(headPitch, LOWEST_AIMED_PITCH)
            : headPitch * CARRIED_PITCH_FOLLOWING_HEAD;
    return new Quaternionf()
        .rotationY(headYaw)
        .rotateX(pitchInFrontOfBody)
        .rotateY(side * TRIGGER_ARM_Y_ANGLE)
        .rotateX(TRIGGER_ARM_X_ANGLE);
  }

  private static boolean isSlim(Player player) {
    return player instanceof AbstractClientPlayer clientPlayer
        && clientPlayer.getSkin().model() == PlayerModelType.SLIM;
  }
}

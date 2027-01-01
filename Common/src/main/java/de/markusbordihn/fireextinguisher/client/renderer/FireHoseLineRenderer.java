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
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.markusbordihn.fireextinguisher.block.FireHydrantBlock;
import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import de.markusbordihn.fireextinguisher.data.FireHoseConnection;
import de.markusbordihn.fireextinguisher.hose.FireHoseConnections;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class FireHoseLineRenderer {

  private static final int SEGMENTS = 24;
  private static final float HOSE_WIDTH = 0.125F;
  private static final float MAX_SAG = 1.0F;
  private static final float TAUT_LENGTH = 1.0F;
  private static final double COUPLING_LEAD = 0.6;
  private static final double FIRST_PERSON_LEAD = 0.5;
  private static final double THIRD_PERSON_LEAD = 0.35;
  private static final float LOWEST_POINT =
      HOSE_WIDTH / 2 - (float) FireHydrantBlock.COUPLING_HEIGHT;
  private static final float HAND_FIELD_OF_VIEW = 70.0F;
  private static final int STRIP_SEPARATOR_VERTICES = 2;
  private static final int[] LIGHT_CANVAS_RGB = {226, 222, 208};
  private static final int[] DARK_CANVAS_RGB = {208, 203, 188};
  private static final float[] SIDE_BRIGHTNESS = {1.0F, 0.8F, 0.6F, 0.8F};

  private FireHoseLineRenderer() {}

  public static void submit(
      SubmitNodeCollector submitNodeCollector,
      Camera camera,
      float partialTick,
      float fieldOfView) {
    Minecraft minecraft = Minecraft.getInstance();
    ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }

    float handToWorldScale =
        (float)
            (Math.tan(fieldOfView * Mth.DEG_TO_RAD / 2)
                / Math.tan(HAND_FIELD_OF_VIEW * Mth.DEG_TO_RAD / 2));
    for (Player player : level.players()) {
      for (InteractionHand hand : InteractionHand.values()) {
        ItemStack itemStack = player.getItemInHand(hand);
        Optional<FireHoseConnection> connection = FireHoseItem.getConnection(itemStack);
        if (connection.isEmpty()) {
          continue;
        }

        BlockPos hydrantPos = connection.get().hydrantPos();
        if (FireHoseConnections.isConnectedTo(level, hydrantPos, player, itemStack)
            && FireHoseConnections.hasHose(level.getBlockState(hydrantPos))) {
          BlockState hydrantState = level.getBlockState(hydrantPos);
          Vec3 couplingPosition = FireHydrantBlock.getCouplingPosition(hydrantState, hydrantPos);
          HoseEnd hoseEnd =
              FireHosePose.isSeenInFirstPerson(player)
                  ? getFirstPersonHoseEnd(camera, player, hand, handToWorldScale)
                  : getThirdPersonHoseEnd(minecraft, player, hand, partialTick);
          Vector3f[][] corners =
              createCorners(
                  createPath(
                      hydrantState.getValue(FireHydrantBlock.FACING).getUnitVec3(),
                      hoseEnd.position().subtract(couplingPosition),
                      hoseEnd.lead()));
          LightRange lightRange =
              getLightRange(level, couplingPosition, player.getEyePosition(partialTick));
          PoseStack poseStack = new PoseStack();
          poseStack.translate(couplingPosition.subtract(camera.position()));
          submitNodeCollector.submitCustomGeometry(
              poseStack,
              RenderTypes.leash(),
              (pose, vertexConsumer) ->
                  renderLine(pose.pose(), vertexConsumer, corners, lightRange));
        }
      }
    }
  }

  private static HoseEnd getThirdPersonHoseEnd(
      Minecraft minecraft, Player player, InteractionHand hand, float partialTick) {
    Matrix4f nozzlePose =
        FireHosePose.getThirdPersonNozzlePose(minecraft, player, hand, partialTick);
    Vector3f position =
        nozzlePose.transformPosition(new Vector3f(FireHosePose.HOSE_END_IN_NOZZLE));
    float side = FireHosePose.getSide(FireHosePose.getArm(player, hand));
    Vector3f awayFromBody = nozzlePose.transformDirection(new Vector3f(side, 0, -1)).normalize();
    return new HoseEnd(
        player.getPosition(partialTick).add(new Vec3(position)),
        new Vec3(awayFromBody.x, -1, awayFromBody.z).scale(THIRD_PERSON_LEAD));
  }

  private static HoseEnd getFirstPersonHoseEnd(
      Camera camera, Player player, InteractionHand hand, float handToWorldScale) {
    float side = FireHosePose.getSide(FireHosePose.getArm(player, hand));
    Matrix4f nozzlePose = FireHoseHandRenderer.getNozzlePose(side).last().pose();
    Vector3f position =
        nozzlePose.transformPosition(new Vector3f(FireHosePose.HOSE_END_IN_NOZZLE));
    Vector3f backward = nozzlePose.transformDirection(new Vector3f(0, 0, 1)).normalize();
    return new HoseEnd(
        camera.position().add(getWorldOffset(camera, position, handToWorldScale)),
        getWorldOffset(camera, backward, handToWorldScale).scale(FIRST_PERSON_LEAD));
  }

  private static Vec3 getWorldOffset(Camera camera, Vector3f viewOffset, float handToWorldScale) {
    Vector3f worldOffset =
        new Vector3f(camera.forwardVector())
            .mul(-viewOffset.z)
            .add(new Vector3f(camera.upVector()).mul(viewOffset.y * handToWorldScale))
            .sub(new Vector3f(camera.leftVector()).mul(viewOffset.x * handToWorldScale));
    return new Vec3(worldOffset);
  }

  private static LightRange getLightRange(
      ClientLevel level, Vec3 couplingPosition, Vec3 holderPosition) {
    BlockPos couplingPos = BlockPos.containing(couplingPosition);
    BlockPos holderPos = BlockPos.containing(holderPosition);
    return new LightRange(
        level.getBrightness(LightLayer.BLOCK, couplingPos),
        level.getBrightness(LightLayer.BLOCK, holderPos),
        level.getBrightness(LightLayer.SKY, couplingPos),
        level.getBrightness(LightLayer.SKY, holderPos));
  }

  private static Vector3f[] createPath(Vec3 couplingDirection, Vec3 holdOffset, Vec3 holdLead) {
    double distance = holdOffset.length();
    float slack = FireExtinguisherConfig.fireHoseLength - TAUT_LENGTH - (float) distance;
    float sag = Mth.clamp(slack / 2, 0, MAX_SAG);
    Vec3 couplingControl = couplingDirection.scale(Math.min(COUPLING_LEAD, distance * 0.4));
    Vec3 gripControl = holdOffset.add(holdLead);
    Vector3f[] path = new Vector3f[SEGMENTS + 1];
    for (int i = 0; i <= SEGMENTS; i++) {
      double progress = i / (double) SEGMENTS;
      double remaining = 1 - progress;
      Vec3 curve =
          couplingControl
              .scale(3 * remaining * remaining * progress)
              .add(gripControl.scale(3 * remaining * progress * progress))
              .add(holdOffset.scale(progress * progress * progress));
      double sagShape = 16 * progress * progress * remaining * remaining;
      double lowestY = Math.min(holdOffset.y * progress, LOWEST_POINT);
      path[i] =
          new Vector3f(
              (float) curve.x,
              (float) Math.max(curve.y - sag * sagShape, lowestY),
              (float) curve.z);
    }
    return path;
  }

  private static void renderLine(
      Matrix4f pose,
      VertexConsumer vertexConsumer,
      Vector3f[][] corners,
      LightRange lightRange) {
    for (int side = 0; side < SIDE_BRIGHTNESS.length; side++) {
      int nextSide = (side + 1) % SIDE_BRIGHTNESS.length;
      for (int i = 0; i <= SEGMENTS; i++) {
        int[] canvasColor = i % 2 == 0 ? LIGHT_CANVAS_RGB : DARK_CANVAS_RGB;
        float brightness = SIDE_BRIGHTNESS[side];
        int light = lightRange.packedAt(i / (float) SEGMENTS);
        int startVertices = i == 0 ? STRIP_SEPARATOR_VERTICES : 1;
        int endVertices = i == SEGMENTS ? STRIP_SEPARATOR_VERTICES : 1;
        for (int j = 0; j < startVertices; j++) {
          addVertex(vertexConsumer, pose, corners[i][side], canvasColor, brightness, light);
        }
        for (int j = 0; j < endVertices; j++) {
          addVertex(vertexConsumer, pose, corners[i][nextSide], canvasColor, brightness, light);
        }
      }
    }
  }

  private static Vector3f[][] createCorners(Vector3f[] path) {
    Vector3f[][] corners = new Vector3f[path.length][];
    Vector3f upward = new Vector3f(0, 1, 0);
    for (int i = 0; i < path.length; i++) {
      Vector3f direction =
          new Vector3f(path[Math.min(i + 1, SEGMENTS)]).sub(path[Math.max(i - 1, 0)]);
      Vector3f sideways = new Vector3f(direction).cross(upward);
      if (sideways.lengthSquared() > Mth.EPSILON) {
        upward = new Vector3f(sideways).cross(direction).normalize();
        sideways.normalize();
      }
      Vector3f sideOffset = new Vector3f(sideways).mul(HOSE_WIDTH / 2);
      Vector3f upOffset = new Vector3f(upward).mul(HOSE_WIDTH / 2);
      corners[i] =
          new Vector3f[] {
            new Vector3f(path[i]).add(sideOffset).add(upOffset),
            new Vector3f(path[i]).sub(sideOffset).add(upOffset),
            new Vector3f(path[i]).sub(sideOffset).sub(upOffset),
            new Vector3f(path[i]).add(sideOffset).sub(upOffset)
          };
    }
    return corners;
  }

  private static void addVertex(
      VertexConsumer vertexConsumer,
      Matrix4f pose,
      Vector3f position,
      int[] canvasColor,
      float brightness,
      int light) {
    vertexConsumer
        .addVertex(pose, position.x, position.y, position.z)
        .setColor(
            (int) (canvasColor[0] * brightness),
            (int) (canvasColor[1] * brightness),
            (int) (canvasColor[2] * brightness),
            255)
        .setLight(light);
  }

  private record HoseEnd(Vec3 position, Vec3 lead) {}

  private record LightRange(int blockStart, int blockEnd, int skyStart, int skyEnd) {

    private int packedAt(float progress) {
      return LightTexture.pack(
          (int) Mth.lerp(progress, this.blockStart, this.blockEnd),
          (int) Mth.lerp(progress, this.skyStart, this.skyEnd));
    }
  }
}

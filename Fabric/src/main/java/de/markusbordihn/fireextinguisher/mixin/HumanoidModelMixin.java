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

package de.markusbordihn.fireextinguisher.mixin;

import de.markusbordihn.fireextinguisher.client.renderer.FireHosePose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {

  @Inject(method = "poseRightArm", at = @At("HEAD"), cancellable = true)
  private void fireExtinguisher$poseRightArm(
      HumanoidRenderState renderState, CallbackInfo callback) {
    this.fireExtinguisher$poseArm(renderState, HumanoidArm.RIGHT, callback);
  }

  @Inject(method = "poseLeftArm", at = @At("HEAD"), cancellable = true)
  private void fireExtinguisher$poseLeftArm(
      HumanoidRenderState renderState, CallbackInfo callback) {
    this.fireExtinguisher$poseArm(renderState, HumanoidArm.LEFT, callback);
  }

  @Unique
  private void fireExtinguisher$poseArm(
      HumanoidRenderState renderState, HumanoidArm arm, CallbackInfo callback) {
    ClientLevel level = Minecraft.getInstance().level;
    if (level == null
        || !(renderState instanceof AvatarRenderState avatarRenderState)
        || !(level.getEntity(avatarRenderState.id) instanceof LivingEntity livingEntity)) {
      return;
    }

    if (FireHosePose.isNozzleInArm(livingEntity, arm)) {
      FireHosePose.poseArms((HumanoidModel<?>) (Object) this, renderState, arm);
      callback.cancel();
    } else if (FireHosePose.isHandleHeldByArm(livingEntity, arm)) {
      callback.cancel();
    }
  }
}

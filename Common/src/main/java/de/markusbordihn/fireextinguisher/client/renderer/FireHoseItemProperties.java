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

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class FireHoseItemProperties {

  public static final ResourceLocation NOZZLE =
      ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "nozzle");
  public static final ResourceLocation AIMED =
      ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "aimed");
  private static final float NOT_CONNECTED = 0.0F;
  private static final float JET = 0.5F;
  private static final float SPRAY = 1.0F;

  private FireHoseItemProperties() {}

  public static float getNozzle(
      ItemStack itemStack, ClientLevel level, LivingEntity livingEntity, int seed) {
    if (livingEntity == null || !FireHosePose.isNozzle(livingEntity, itemStack)) {
      return NOT_CONNECTED;
    }
    return FireHoseItem.getMode(itemStack) == FireHoseMode.JET ? JET : SPRAY;
  }

  public static float getAimed(
      ItemStack itemStack, ClientLevel level, LivingEntity livingEntity, int seed) {
    return livingEntity != null && FireHosePose.isAimed(livingEntity, itemStack) ? 1 : 0;
  }
}

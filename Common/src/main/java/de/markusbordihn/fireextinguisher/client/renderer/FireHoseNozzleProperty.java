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

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record FireHoseNozzleProperty() implements SelectItemModelProperty<FireHoseMode> {

  public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "nozzle");
  public static final SelectItemModelProperty.Type<FireHoseNozzleProperty, FireHoseMode> TYPE =
      SelectItemModelProperty.Type.create(
          MapCodec.unit(new FireHoseNozzleProperty()), FireHoseMode.CODEC);

  @Override
  public FireHoseMode get(
      ItemStack itemStack,
      ClientLevel level,
      LivingEntity livingEntity,
      int seed,
      ItemDisplayContext displayContext) {
    return livingEntity != null && FireHosePose.isNozzle(livingEntity, itemStack)
        ? FireHoseItem.getMode(itemStack)
        : null;
  }

  @Override
  public SelectItemModelProperty.Type<FireHoseNozzleProperty, FireHoseMode> type() {
    return TYPE;
  }

  @Override
  public Codec<FireHoseMode> valueCodec() {
    return FireHoseMode.CODEC;
  }
}

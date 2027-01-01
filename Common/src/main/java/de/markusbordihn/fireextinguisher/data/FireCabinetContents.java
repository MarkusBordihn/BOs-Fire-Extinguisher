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

package de.markusbordihn.fireextinguisher.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public record FireCabinetContents(ItemStack hose, ItemStack item) {

  public static final FireCabinetContents EMPTY =
      new FireCabinetContents(ItemStack.EMPTY, ItemStack.EMPTY);

  // Forge 1.20.1: ItemStack.CODEC drops the capability data, only save and of keep it.
  private static final Codec<ItemStack> ITEM_STACK_CODEC =
      CompoundTag.CODEC.xmap(ItemStack::of, itemStack -> itemStack.save(new CompoundTag()));

  private static final Codec<FireCabinetContents> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      ITEM_STACK_CODEC
                          .optionalFieldOf("Hose", ItemStack.EMPTY)
                          .forGetter(FireCabinetContents::hose),
                      ITEM_STACK_CODEC
                          .optionalFieldOf("Item", ItemStack.EMPTY)
                          .forGetter(FireCabinetContents::item))
                  .apply(instance, FireCabinetContents::new));

  public static FireCabinetContents fromTag(Tag tag) {
    return CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(EMPTY);
  }

  public Tag createTag() {
    return CODEC.encodeStart(NbtOps.INSTANCE, this).result().orElseGet(CompoundTag::new);
  }

  public FireCabinetContents withHose(ItemStack updatedHose) {
    return new FireCabinetContents(updatedHose, this.item);
  }

  public FireCabinetContents withItem(ItemStack updatedItem) {
    return new FireCabinetContents(this.hose, updatedItem);
  }

  public boolean isEmpty() {
    return this.hose.isEmpty() && this.item.isEmpty();
  }
}

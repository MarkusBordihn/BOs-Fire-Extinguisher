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

package de.markusbordihn.fireextinguisher.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FireExtinguisherBlockEntity extends BlockEntity {

  private static final String PLACED_ITEM_TAG = "PlacedItem";

  private ItemStack placedItem = ItemStack.EMPTY;

  public FireExtinguisherBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(BlockEntityTypes.fireExtinguisher(), blockPos, blockState);
  }

  public ItemStack getPlacedItem() {
    return this.placedItem;
  }

  public void setPlacedItem(ItemStack itemStack) {
    this.placedItem = itemStack.copyWithCount(1);
    this.setChanged();
  }

  @Override
  protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
    super.loadAdditional(compoundTag, registries);
    this.placedItem =
        ItemStack.parseOptional(registries, compoundTag.getCompound(PLACED_ITEM_TAG));
  }

  @Override
  protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
    super.saveAdditional(compoundTag, registries);
    if (!this.placedItem.isEmpty()) {
      compoundTag.put(PLACED_ITEM_TAG, this.placedItem.save(registries));
    }
  }
}

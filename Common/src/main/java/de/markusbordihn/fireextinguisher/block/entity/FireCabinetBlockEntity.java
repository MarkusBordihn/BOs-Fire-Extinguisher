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

import de.markusbordihn.fireextinguisher.data.FireCabinetContents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FireCabinetBlockEntity extends BlockEntity {

  private static final String CONTENTS_TAG = "Contents";

  private FireCabinetContents contents = FireCabinetContents.EMPTY;

  public FireCabinetBlockEntity(BlockPos blockPos, BlockState blockState) {
    super(BlockEntityTypes.fireCabinet(), blockPos, blockState);
  }

  public FireCabinetContents getContents() {
    return this.contents;
  }

  public void setContents(FireCabinetContents updatedContents) {
    this.contents = updatedContents;
    this.setChanged();
  }

  @Override
  public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
    super.preRemoveSideEffects(blockPos, blockState);
    double x = blockPos.getX();
    double y = blockPos.getY();
    double z = blockPos.getZ();
    Containers.dropItemStack(this.level, x, y, z, this.contents.hose());
    Containers.dropItemStack(this.level, x, y, z, this.contents.item());
  }

  @Override
  protected void loadAdditional(ValueInput valueInput) {
    super.loadAdditional(valueInput);
    this.contents =
        valueInput.read(CONTENTS_TAG, FireCabinetContents.CODEC).orElse(FireCabinetContents.EMPTY);
  }

  @Override
  protected void saveAdditional(ValueOutput valueOutput) {
    super.saveAdditional(valueOutput);
    valueOutput.store(CONTENTS_TAG, FireCabinetContents.CODEC, this.contents);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return this.saveWithoutMetadata(registries);
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }
}

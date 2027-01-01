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

package de.markusbordihn.fireextinguisher.block;

import de.markusbordihn.fireextinguisher.alarm.FireAlarmNetwork;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

final class RedstoneSignalTracer {

  private static final int MAX_WIRE_DISTANCE = 14;

  private final ServerLevel serverLevel;
  private final Map<BlockPos, Integer> wireDistances = new HashMap<>();
  private final Queue<BlockPos> pendingWires = new ArrayDeque<>();
  private final Set<BlockPos> visitedAlarms = new HashSet<>();
  private final Queue<BlockPos> pendingAlarms = new ArrayDeque<>();

  private RedstoneSignalTracer(ServerLevel serverLevel) {
    this.serverLevel = serverLevel;
  }

  static boolean hasExternalSignal(
      ServerLevel serverLevel, BlockPos alarmPos, BlockState alarmState) {
    return new RedstoneSignalTracer(serverLevel).trace(alarmPos, alarmState);
  }

  private boolean trace(BlockPos alarmPos, BlockState alarmState) {
    this.visitedAlarms.add(alarmPos.immutable());
    if (this.isFedByNeighbours(alarmPos, alarmState)) {
      return true;
    }

    while (!this.pendingWires.isEmpty() || !this.pendingAlarms.isEmpty()) {
      boolean isFed =
          this.pendingWires.isEmpty()
              ? this.isAlarmFed(this.pendingAlarms.remove())
              : this.isWireFed(this.pendingWires.remove());
      if (isFed) {
        return true;
      }
    }
    return false;
  }

  private boolean isAlarmFed(BlockPos alarmPos) {
    if (!this.serverLevel.isLoaded(alarmPos)) {
      return true;
    }

    BlockState alarmState = this.serverLevel.getBlockState(alarmPos);
    if (!(alarmState.getBlock() instanceof AbstractFireAlarmSignalBlock alarmBlock)) {
      return false;
    }

    if (alarmBlock.hasOwnAlarmCause(this.serverLevel, alarmPos, alarmState)) {
      return true;
    }

    if (alarmBlock.isAlarmTarget()) {
      FireAlarmNetwork.findActivePanelsCovering(this.serverLevel, alarmPos)
          .forEach(this::visitAlarm);
    }
    return this.isFedByNeighbours(alarmPos, alarmState);
  }

  private boolean isFedByNeighbours(BlockPos alarmPos, BlockState alarmState) {
    Direction supportDirection = AbstractFireAlarmSignalBlock.getSupportDirection(alarmState);
    for (Direction direction : Direction.values()) {
      if (direction != supportDirection
          && this.isFedThrough(alarmPos.relative(direction), direction, 0, false)) {
        return true;
      }
    }
    return false;
  }

  private boolean isWireFed(BlockPos wirePos) {
    int distance = this.wireDistances.get(wirePos);
    for (Direction direction : Direction.values()) {
      BlockPos neighbourPos = wirePos.relative(direction);
      if (this.isFedThrough(neighbourPos, direction, distance, true)) {
        return true;
      }

      if (direction.getAxis().isHorizontal()) {
        this.visitConnectedWires(wirePos, neighbourPos, distance + 1);
      }
    }
    return false;
  }

  private void visitConnectedWires(BlockPos wirePos, BlockPos neighbourPos, int distance) {
    this.visitWire(neighbourPos, distance);
    if (!this.isConductor(neighbourPos)) {
      this.visitWire(neighbourPos.below(), distance);
    } else if (!this.isConductor(wirePos.above())) {
      this.visitWire(neighbourPos.above(), distance);
    }
  }

  private boolean isConductor(BlockPos blockPos) {
    return this.serverLevel.isLoaded(blockPos)
        && this.serverLevel.getBlockState(blockPos).isRedstoneConductor(this.serverLevel, blockPos);
  }

  private boolean isFedThrough(
      BlockPos feederPos, Direction direction, int distance, boolean isWireReceiver) {
    if (!this.serverLevel.isLoaded(feederPos)) {
      return isWireReceiver;
    }

    BlockState feederState = this.serverLevel.getBlockState(feederPos);
    int signal = feederState.getSignal(this.serverLevel, feederPos, direction);
    if (this.isExternalSource(feederPos, feederState, signal, distance, isWireReceiver)) {
      return true;
    }

    if (!this.isConductor(feederPos)) {
      return false;
    }

    for (Direction side : Direction.values()) {
      BlockPos sourcePos = feederPos.relative(side);
      if (!this.serverLevel.isLoaded(sourcePos)) {
        continue;
      }

      BlockState sourceState = this.serverLevel.getBlockState(sourcePos);
      int directSignal = sourceState.getDirectSignal(this.serverLevel, sourcePos, side);
      if (this.isExternalSource(sourcePos, sourceState, directSignal, distance, isWireReceiver)) {
        return true;
      }
    }
    return false;
  }

  private boolean isExternalSource(
      BlockPos sourcePos,
      BlockState sourceState,
      int signal,
      int distance,
      boolean isWireReceiver) {
    if (signal <= 0) {
      return false;
    }

    if (AbstractFireAlarmSignalBlock.isAlarmNetworkOutput(sourceState)) {
      this.visitAlarm(sourcePos);
      return false;
    }

    if (sourceState.is(Blocks.REDSTONE_WIRE)) {
      if (!isWireReceiver) {
        this.visitWire(sourcePos, 0);
      }
      return false;
    }
    return signal > distance;
  }

  private void visitAlarm(BlockPos alarmPos) {
    BlockPos immutablePos = alarmPos.immutable();
    if (this.visitedAlarms.add(immutablePos)) {
      this.pendingAlarms.add(immutablePos);
    }
  }

  private void visitWire(BlockPos wirePos, int distance) {
    if (distance > MAX_WIRE_DISTANCE || !this.serverLevel.isLoaded(wirePos)) {
      return;
    }

    BlockState wireState = this.serverLevel.getBlockState(wirePos);
    if (!wireState.is(Blocks.REDSTONE_WIRE) || wireState.getValue(RedstoneWireBlock.POWER) == 0) {
      return;
    }

    BlockPos immutablePos = wirePos.immutable();
    if (distance < this.wireDistances.getOrDefault(immutablePos, Integer.MAX_VALUE)) {
      this.wireDistances.put(immutablePos, distance);
      this.pendingWires.add(immutablePos);
    }
  }
}

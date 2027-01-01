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

package de.markusbordihn.fireextinguisher.utils;

import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;

public class Watering {

  private static final int GROWTH_PARTICLES = 8;

  private Watering() {}

  public static void waterPlantsWithin(
      ServerLevel serverLevel,
      BlockPos center,
      int radiusX,
      int radiusY,
      int radiusZ,
      Predicate<BlockPos> mayChange) {
    for (BlockPos blockPos :
        BlockPos.withinBoxByManhattanDistance(center, radiusX, radiusY, radiusZ)) {
      if (!serverLevel.isLoaded(blockPos) || !mayChange.test(blockPos)) {
        continue;
      }

      BlockState blockState = serverLevel.getBlockState(blockPos);
      if (blockState.getBlock() instanceof FarmlandBlock) {
        moistenFarmland(serverLevel, blockPos, blockState);
      } else if (blockState.is(BlockTags.CROPS) || blockState.is(BlockTags.SAPLINGS)) {
        growByChance(serverLevel, blockPos.immutable(), blockState);
      }
    }
  }

  public static void hardenConcretePowderWithin(
      ServerLevel serverLevel,
      BlockPos center,
      int radiusX,
      int radiusY,
      int radiusZ,
      Predicate<BlockPos> mayChange) {
    BlockState landedInWater = Blocks.WATER.defaultBlockState();
    for (BlockPos blockPos :
        BlockPos.withinBoxByManhattanDistance(center, radiusX, radiusY, radiusZ)) {
      if (!serverLevel.isLoaded(blockPos) || !mayChange.test(blockPos)) {
        continue;
      }

      BlockState blockState = serverLevel.getBlockState(blockPos);
      if (blockState.getBlock() instanceof ConcretePowderBlock concretePowder) {
        concretePowder.onLand(serverLevel, blockPos.immutable(), blockState, landedInWater, null);
      }
    }
  }

  private static void moistenFarmland(
      ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
    if (blockState.getValue(FarmlandBlock.MOISTURE) < FarmlandBlock.MAX_MOISTURE) {
      serverLevel.setBlock(
          blockPos,
          blockState.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE),
          Block.UPDATE_CLIENTS);
    }
  }

  private static void growByChance(
      ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
    if (blockState.isRandomlyTicking()
        && serverLevel.getRandom().nextInt(100) < FireExtinguisherConfig.fireHoseGrowthChance) {
      blockState.randomTick(serverLevel, blockPos, serverLevel.getRandom());
      if (serverLevel.getBlockState(blockPos) != blockState) {
        showGrowth(serverLevel, blockPos);
      }
    }
  }

  private static void showGrowth(ServerLevel serverLevel, BlockPos blockPos) {
    serverLevel.sendParticles(
        ParticleTypes.HAPPY_VILLAGER,
        blockPos.getX() + 0.5,
        blockPos.getY() + 0.9,
        blockPos.getZ() + 0.5,
        GROWTH_PARTICLES,
        0.3,
        0.25,
        0.3,
        0);
  }
}

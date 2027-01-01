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

package de.markusbordihn.fireextinguisher.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class ExitSignTestHelper {

  private static final BlockPos WALL_POS = new BlockPos(1, 1, 2);
  private static final int BLOCKS_BELOW_ZERO = 8;

  private ExitSignTestHelper() {}

  public static void testWallPlacementBelowZero(GameTestHelper helper, Block exitSign) {
    BlockPos wallPos = helper.absolutePos(WALL_POS).atY(-BLOCKS_BELOW_ZERO);
    helper.assertTrue(
        attachFaceForClickAt(helper, exitSign, wallPos, 0.5) == AttachFace.WALL,
        "Clicking the middle of a wall below Y=0 does not mount the sign on the wall");
    helper.assertTrue(
        attachFaceForClickAt(helper, exitSign, wallPos, 0.1) == AttachFace.FLOOR,
        "Clicking the lower edge of a wall below Y=0 does not place the sign on the floor");
    helper.assertTrue(
        attachFaceForClickAt(helper, exitSign, wallPos, 0.9) == AttachFace.CEILING,
        "Clicking the upper edge of a wall below Y=0 does not hang the sign from the ceiling");
  }

  private static AttachFace attachFaceForClickAt(
      GameTestHelper helper, Block exitSign, BlockPos wallPos, double clickHeight) {
    Vec3 clickLocation = Vec3.atLowerCornerOf(wallPos).add(0.5, clickHeight, 0);
    BlockPlaceContext context =
        new BlockPlaceContext(
            helper.makeMockPlayer(GameType.CREATIVE),
            InteractionHand.MAIN_HAND,
            new ItemStack(exitSign),
            new BlockHitResult(clickLocation, Direction.NORTH, wallPos, false));
    return exitSign.getStateForPlacement(context).getValue(BlockStateProperties.ATTACH_FACE);
  }
}

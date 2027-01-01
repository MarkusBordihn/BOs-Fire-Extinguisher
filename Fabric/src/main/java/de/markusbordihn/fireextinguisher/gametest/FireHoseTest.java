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

import de.markusbordihn.fireextinguisher.block.FireStationBlocks;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

@SuppressWarnings("unused")
public class FireHoseTest {

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testConnectsAndDisconnects(GameTestHelper helper) {
    FireHoseTestHelper.testConnectsAndDisconnects(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testSneakingConnects(GameTestHelper helper) {
    FireHoseTestHelper.testSneakingConnects(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(
      structure = "fire_extinguisher:gametest.3x3x3",
      maxTicks = FireHoseTestHelper.TIMEOUT_TICKS)
  public void testHoldsUntilLengthIsExceeded(GameTestHelper helper) {
    FireHoseTestHelper.testHoldsUntilLengthIsExceeded(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testRejectsSecondPlayer(GameTestHelper helper) {
    FireHoseTestHelper.testRejectsSecondPlayer(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testDisconnectsOutsideOfHands(GameTestHelper helper) {
    FireHoseTestHelper.testDisconnectsOutsideOfHands(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testDisconnectsFromMissingHydrant(GameTestHelper helper) {
    FireHoseTestHelper.testDisconnectsFromMissingHydrant(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testDisconnectsForOtherPlayer(GameTestHelper helper) {
    FireHoseTestHelper.testDisconnectsForOtherPlayer(
        helper, FireStationBlocks.FIRE_HYDRANT, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(
      structure = "fire_extinguisher:gametest.3x3x3",
      maxTicks = FireHoseTestHelper.TIMEOUT_TICKS)
  public void testHydrantHealsItself(GameTestHelper helper) {
    FireHoseTestHelper.testHydrantHealsItself(helper, FireStationBlocks.FIRE_HYDRANT);
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testUseRequiresConnection(GameTestHelper helper) {
    FireHoseTestHelper.testUseRequiresConnection(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testSneakingSwitchesMode(GameTestHelper helper) {
    FireHoseTestHelper.testSneakingSwitchesMode(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3", skyAccess = true)
  public void testJetExtinguishesOnlyWithinRange(GameTestHelper helper) {
    FireHoseTestHelper.testExtinguishesOnlyWithinRange(
        helper, ModItems.FIRE_HOSE, FireHoseMode.JET);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3", skyAccess = true)
  public void testSprayExtinguishesOnlyWithinRange(GameTestHelper helper) {
    FireHoseTestHelper.testExtinguishesOnlyWithinRange(
        helper, ModItems.FIRE_HOSE, FireHoseMode.SPRAY);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3", skyAccess = true)
  public void testSpraySoaksGround(GameTestHelper helper) {
    FireHoseTestHelper.testSpraySoaksGround(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3", skyAccess = true)
  public void testSprayGrowsCropsByChance(GameTestHelper helper) {
    FireHoseTestHelper.testSprayGrowsCropsByChance(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3", skyAccess = true)
  public void testJetFillsCauldron(GameTestHelper helper) {
    FireHoseTestHelper.testJetFillsCauldron(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testJetPushesAndPutsOutMob(GameTestHelper helper) {
    FireHoseTestHelper.testJetPushesAndPutsOutMob(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testJetPushesPlayerSteadily(GameTestHelper helper) {
    FireHoseTestHelper.testJetPushesPlayerSteadily(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.3x3x3")
  public void testJetHurtsBlaze(GameTestHelper helper) {
    FireHoseTestHelper.testJetHurtsBlaze(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }
}

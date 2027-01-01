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

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.ModBlocks;
import de.markusbordihn.fireextinguisher.item.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;

@SuppressWarnings("unused")
@GameTestHolder(Constants.MOD_ID)
public class FireCabinetTest {

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testStowsHoseBeforeItem(GameTestHelper helper) {
    FireCabinetTestHelper.testStowsHoseBeforeItem(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testStowsSingleItem(GameTestHelper helper) {
    FireCabinetTestHelper.testStowsSingleItem(helper, ModBlocks.FIRE_CABINET.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testTakesClickedPart(GameTestHelper helper) {
    FireCabinetTestHelper.testTakesClickedPart(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testTakesOnlyStoredPartFromAnywhere(GameTestHelper helper) {
    FireCabinetTestHelper.testTakesOnlyStoredPartFromAnywhere(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testSneakingTogglesDoors(GameTestHelper helper) {
    FireCabinetTestHelper.testSneakingTogglesDoors(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testEmptyHandTogglesEmptyCabinet(GameTestHelper helper) {
    FireCabinetTestHelper.testEmptyHandTogglesEmptyCabinet(helper, ModBlocks.FIRE_CABINET.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testStowsFromOffhand(GameTestHelper helper) {
    FireCabinetTestHelper.testStowsFromOffhand(helper, ModBlocks.FIRE_CABINET.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testStowingDisconnectsHose(GameTestHelper helper) {
    FireCabinetTestHelper.testStowingDisconnectsHose(
        helper,
        ModBlocks.FIRE_CABINET.get(),
        ModBlocks.FIRE_HYDRANT.get(),
        ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testContentsSurviveSaving(GameTestHelper helper) {
    FireCabinetTestHelper.testContentsSurviveSaving(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testEmptiedCabinetIsSentToClients(GameTestHelper helper) {
    FireCabinetTestHelper.testEmptiedCabinetIsSentToClients(helper, ModBlocks.FIRE_CABINET.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testBreakingDropsContents(GameTestHelper helper) {
    FireCabinetTestHelper.testBreakingDropsContents(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testRemovingWallDropsCabinet(GameTestHelper helper) {
    FireCabinetTestHelper.testRemovingWallDropsCabinet(
        helper, ModBlocks.FIRE_CABINET.get(), ModItems.FIRE_HOSE.get());
    helper.succeed();
  }

  @GameTest(template = "fire_extinguisher:gametest.3x3x3")
  public void testOnlyMountsOnWalls(GameTestHelper helper) {
    FireCabinetTestHelper.testOnlyMountsOnWalls(helper, ModBlocks.FIRE_CABINET.get());
    helper.succeed();
  }
}

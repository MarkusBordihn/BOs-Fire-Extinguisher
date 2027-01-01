/*
 * Copyright 2023 Markus Bordihn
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
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.gametest.GameTestHolder;

@SuppressWarnings("unused")
@GameTestHolder(Constants.MOD_ID)
public class FireAlarmControlPanelTest {

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testRedstonePowersAlarmsInRange(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testRedstonePowersAlarmsInRange(
        helper, ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(), ModBlocks.FIRE_ALARM_BELL.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testSmokeDetectorTriggersPanelWithoutWiring(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testSmokeDetectorTriggersPanelWithoutWiring(
        helper,
        ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(),
        ModBlocks.FIRE_ALARM_BELL.get(),
        ModBlocks.FIRE_ALARM_SMOKE_DETECTOR.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testDoesNotPowerAlarmsOutOfRange(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testDoesNotPowerAlarmsOutOfRange(
        helper, ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(), ModBlocks.FIRE_ALARM_BELL.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testResetReleasesSwitchAndAlarms(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testResetReleasesSwitchAndAlarms(
        helper,
        ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(),
        ModBlocks.FIRE_ALARM_BELL.get(),
        ModBlocks.FIRE_ALARM_SWITCH.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.LATCHING_BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testLatchingKeepsAlarmsUntilReset(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testLatchingKeepsAlarmsUntilReset(
        helper, ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(), ModBlocks.FIRE_ALARM_BELL.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testPanelAndLightOnSameDustAreReleased(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testPanelAndLightOnSameDustAreReleased(
        helper, ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(), ModBlocks.FIRE_ALARM_LIGHT.get());
  }

  @GameTest(
      template = "fire_extinguisher:gametest.3x3x3",
      batch = FireAlarmControlPanelTestHelper.BATCH,
      timeoutTicks = FireAlarmControlPanelTestHelper.TIMEOUT_TICKS)
  public void testSmokeDetectorRestoresAlarmAfterRestart(GameTestHelper helper) {
    FireAlarmControlPanelTestHelper.testSmokeDetectorRestoresAlarmAfterRestart(
        helper,
        ModBlocks.FIRE_ALARM_CONTROL_PANEL.get(),
        ModBlocks.FIRE_ALARM_BELL.get(),
        ModBlocks.FIRE_ALARM_SMOKE_DETECTOR.get());
  }

  // Forge runs batches as "<namespace>.<lowercase batch>" but keys @AfterBatch by the raw name.
  @AfterBatch(batch = Constants.MOD_ID + "." + FireAlarmControlPanelTestHelper.BATCH)
  public void restoreConfiguredPanelSettings(ServerLevel serverLevel) {
    FireAlarmControlPanelTestHelper.restoreConfiguredPanelSettings();
  }

  @AfterBatch(batch = Constants.MOD_ID + "." + FireAlarmControlPanelTestHelper.LATCHING_BATCH)
  public void restoreConfiguredLatchingSettings(ServerLevel serverLevel) {
    FireAlarmControlPanelTestHelper.restoreConfiguredPanelSettings();
  }
}

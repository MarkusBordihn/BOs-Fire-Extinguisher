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

import de.markusbordihn.fireextinguisher.alarm.FireAlarmNetwork;
import de.markusbordihn.fireextinguisher.block.AbstractFireAlarmSignalBlock;
import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;

public class FireAlarmControlPanelTestHelper {

  public static final int TIMEOUT_TICKS = 300;
  public static final String BATCH = "fire_alarm_control_panel";
  public static final String LATCHING_BATCH = "fire_alarm_control_panel_latching";
  private static final int ISOLATED_PANEL_RADIUS = 1;
  private static final BlockPos PANEL_POS = new BlockPos(1, 2, 1);
  private static final BlockPos BELL_POS = new BlockPos(0, 2, 1);
  private static final BlockPos REDSTONE_POS = new BlockPos(2, 2, 1);
  private static final BlockPos DETECTOR_POS = new BlockPos(1, 1, 2);
  private static final BlockPos FIRE_POS = new BlockPos(2, 1, 2);
  private static final BlockPos SWITCH_POS = new BlockPos(2, 1, 1);
  private static final BlockPos DUST_POS = new BlockPos(2, 2, 1);
  private static final BlockPos DUST_SOURCE_POS = new BlockPos(2, 2, 2);
  private static final BlockPos DUST_LIGHT_POS = new BlockPos(2, 2, 0);
  private static final BlockPos OUT_OF_RANGE_PANEL_POS = new BlockPos(0, 2, 1);
  private static final BlockPos OUT_OF_RANGE_BELL_POS = new BlockPos(2, 2, 1);
  private static final BlockPos OUT_OF_RANGE_REDSTONE_POS = new BlockPos(0, 2, 0);

  private static boolean panelRadiusIsolated = false;
  private static int defaultRadiusX;
  private static int defaultRadiusY;
  private static int defaultRadiusZ;
  private static boolean latchingEnabled = false;
  private static boolean defaultLatching;

  private FireAlarmControlPanelTestHelper() {}

  public static void testRedstonePowersAlarmsInRange(
      GameTestHelper helper, Block controlPanel, Block alarmBell) {
    isolatePanelFromNeighbourTests();
    placePanelAndBell(helper, controlPanel, alarmBell);
    helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK);
    helper
        .startSequence()
        .thenExecuteAfter(10, () -> assertPanelAndBellPowered(helper, true))
        .thenExecuteAfter(30, () -> helper.destroyBlock(REDSTONE_POS))
        .thenExecuteAfter(20, () -> assertPanelAndBellPowered(helper, false))
        .thenExecuteAfter(190, () -> assertPanelAndBellPowered(helper, false))
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  public static void testSmokeDetectorTriggersPanelWithoutWiring(
      GameTestHelper helper, Block controlPanel, Block alarmBell, Block smokeDetector) {
    isolatePanelFromNeighbourTests();
    placePanelAndBell(helper, controlPanel, alarmBell);
    placeDetectorNextToFire(helper, smokeDetector);
    helper
        .startSequence()
        .thenExecuteAfter(
            20,
            () -> {
              assertPowered(helper, DETECTOR_POS, true);
              assertPanelAndBellPowered(helper, true);
            })
        .thenExecuteAfter(10, () -> helper.setBlock(FIRE_POS, Blocks.AIR))
        .thenExecuteAfter(
            170,
            () -> {
              assertPowered(helper, DETECTOR_POS, false);
              assertPanelAndBellPowered(helper, false);
            })
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  public static void testPanelAndLightOnSameDustAreReleased(
      GameTestHelper helper, Block controlPanel, Block alarmLight) {
    isolatePanelFromNeighbourTests();
    helper.setBlock(PANEL_POS.south(), Blocks.STONE);
    helper.setBlock(PANEL_POS, GameTestHelpers.wallMountedFacingNorth(controlPanel));
    helper.setBlock(DUST_POS.below(), Blocks.STONE);
    helper.setBlock(DUST_POS, Blocks.REDSTONE_WIRE);
    helper.setBlock(DUST_LIGHT_POS.below(), Blocks.STONE);
    helper.setBlock(
        DUST_LIGHT_POS,
        alarmLight
            .defaultBlockState()
            .setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.FLOOR));
    helper.setBlock(DUST_SOURCE_POS, Blocks.REDSTONE_BLOCK);
    helper
        .startSequence()
        .thenExecuteAfter(
            10,
            () -> {
              assertPowered(helper, PANEL_POS, true);
              assertPowered(helper, DUST_LIGHT_POS, true);
            })
        .thenExecute(() -> helper.destroyBlock(DUST_SOURCE_POS))
        .thenExecuteAfter(
            2 * AbstractFireAlarmSignalBlock.ACTION_TICK_INTERVAL + 10,
            () -> {
              assertPowered(helper, PANEL_POS, false);
              assertPowered(helper, DUST_LIGHT_POS, false);
              helper.assertBlockProperty(DUST_POS, RedStoneWireBlock.POWER, 0);
            })
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  public static void testSmokeDetectorRestoresAlarmAfterRestart(
      GameTestHelper helper, Block controlPanel, Block alarmBell, Block smokeDetector) {
    isolatePanelFromNeighbourTests();
    placePanelAndBell(helper, controlPanel, alarmBell);
    placeDetectorNextToFire(helper, smokeDetector);
    helper
        .startSequence()
        .thenExecuteAfter(20, () -> assertPanelAndBellPowered(helper, true))
        .thenExecute(
            () ->
                FireAlarmNetwork.deactivateSource(
                    helper.getLevel(), helper.absolutePos(DETECTOR_POS)))
        .thenExecute(() -> assertPanelAndBellPowered(helper, false))
        .thenExecuteAfter(
            AbstractFireAlarmSignalBlock.ACTION_TICK_INTERVAL + 5,
            () -> assertPanelAndBellPowered(helper, true))
        .thenExecute(() -> helper.setBlock(FIRE_POS, Blocks.AIR))
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  public static void testDoesNotPowerAlarmsOutOfRange(
      GameTestHelper helper, Block controlPanel, Block alarmBell) {
    isolatePanelFromNeighbourTests();
    helper.setBlock(OUT_OF_RANGE_PANEL_POS.south(), Blocks.STONE);
    helper.setBlock(OUT_OF_RANGE_BELL_POS.south(), Blocks.STONE);
    helper.setBlock(OUT_OF_RANGE_PANEL_POS, GameTestHelpers.wallMountedFacingNorth(controlPanel));
    helper.setBlock(OUT_OF_RANGE_BELL_POS, GameTestHelpers.wallMountedFacingNorth(alarmBell));
    assertPowered(helper, OUT_OF_RANGE_PANEL_POS, false);
    assertPowered(helper, OUT_OF_RANGE_BELL_POS, false);
    helper.setBlock(OUT_OF_RANGE_REDSTONE_POS, Blocks.REDSTONE_BLOCK);
    helper
        .startSequence()
        .thenExecuteAfter(
            20,
            () -> {
              assertPowered(helper, OUT_OF_RANGE_PANEL_POS, true);
              assertPowered(helper, OUT_OF_RANGE_BELL_POS, false);
            })
        .thenExecuteAfter(60, () -> assertPowered(helper, OUT_OF_RANGE_BELL_POS, false))
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, OUT_OF_RANGE_PANEL_POS))
        .thenSucceed();
  }

  public static void testResetReleasesSwitchAndAlarms(
      GameTestHelper helper, Block controlPanel, Block alarmBell, Block alarmSwitch) {
    isolatePanelFromNeighbourTests();
    placePanelAndBell(helper, controlPanel, alarmBell);
    helper.setBlock(SWITCH_POS.south(), Blocks.STONE);
    helper.setBlock(SWITCH_POS, GameTestHelpers.wallMountedFacingNorth(alarmSwitch));
    Player player = helper.makeMockPlayer(GameType.CREATIVE);
    helper
        .startSequence()
        .thenExecute(() -> helper.useBlock(SWITCH_POS, player))
        .thenExecuteAfter(
            10,
            () -> {
              assertPowered(helper, SWITCH_POS, true);
              assertPanelAndBellPowered(helper, true);
            })
        .thenExecute(() -> helper.useBlock(PANEL_POS, player))
        .thenExecuteAfter(
            10,
            () -> {
              assertPowered(helper, SWITCH_POS, false);
              assertPanelAndBellPowered(helper, false);
            })
        .thenExecuteAfter(100, () -> assertPanelAndBellPowered(helper, false))
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  public static void testLatchingKeepsAlarmsUntilReset(
      GameTestHelper helper, Block controlPanel, Block alarmBell) {
    isolatePanelFromNeighbourTests();
    enableLatching();
    placePanelAndBell(helper, controlPanel, alarmBell);
    helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK);
    Player player = helper.makeMockPlayer(GameType.CREATIVE);
    helper
        .startSequence()
        .thenExecuteAfter(10, () -> assertPanelAndBellPowered(helper, true))
        .thenExecute(() -> helper.destroyBlock(REDSTONE_POS))
        .thenExecuteAfter(100, () -> assertPanelAndBellPowered(helper, true))
        .thenExecute(() -> helper.useBlock(PANEL_POS, player))
        .thenExecuteAfter(10, () -> assertPanelAndBellPowered(helper, false))
        .thenExecuteAfter(100, () -> assertPanelAndBellPowered(helper, false))
        .thenExecute(() -> removePanelBeforeRadiusIsRestored(helper, PANEL_POS))
        .thenSucceed();
  }

  private static void removePanelBeforeRadiusIsRestored(GameTestHelper helper, BlockPos panelPos) {
    helper.setBlock(panelPos, Blocks.AIR);
  }

  private static void isolatePanelFromNeighbourTests() {
    if (!panelRadiusIsolated) {
      defaultRadiusX = FireExtinguisherConfig.fireAlarmControlPanelRadiusX;
      defaultRadiusY = FireExtinguisherConfig.fireAlarmControlPanelRadiusY;
      defaultRadiusZ = FireExtinguisherConfig.fireAlarmControlPanelRadiusZ;
      panelRadiusIsolated = true;
    }
    FireExtinguisherConfig.fireAlarmControlPanelRadiusX = ISOLATED_PANEL_RADIUS;
    FireExtinguisherConfig.fireAlarmControlPanelRadiusY = ISOLATED_PANEL_RADIUS;
    FireExtinguisherConfig.fireAlarmControlPanelRadiusZ = ISOLATED_PANEL_RADIUS;
  }

  private static void enableLatching() {
    if (!latchingEnabled) {
      defaultLatching = FireExtinguisherConfig.fireAlarmControlPanelLatching;
      latchingEnabled = true;
    }
    FireExtinguisherConfig.fireAlarmControlPanelLatching = true;
  }

  public static void restoreConfiguredPanelSettings() {
    if (panelRadiusIsolated) {
      FireExtinguisherConfig.fireAlarmControlPanelRadiusX = defaultRadiusX;
      FireExtinguisherConfig.fireAlarmControlPanelRadiusY = defaultRadiusY;
      FireExtinguisherConfig.fireAlarmControlPanelRadiusZ = defaultRadiusZ;
      panelRadiusIsolated = false;
    }
    if (latchingEnabled) {
      FireExtinguisherConfig.fireAlarmControlPanelLatching = defaultLatching;
      latchingEnabled = false;
    }
  }

  private static void placeDetectorNextToFire(GameTestHelper helper, Block smokeDetector) {
    helper.setBlock(DETECTOR_POS.below(), Blocks.STONE);
    helper.setBlock(FIRE_POS.below(), Blocks.NETHERRACK);
    helper.setBlock(
        DETECTOR_POS,
        smokeDetector
            .defaultBlockState()
            .setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.FLOOR));
    helper.setBlock(FIRE_POS, Blocks.FIRE);
  }

  private static void placePanelAndBell(
      GameTestHelper helper, Block controlPanel, Block alarmBell) {
    helper.setBlock(PANEL_POS.south(), Blocks.STONE);
    helper.setBlock(BELL_POS.south(), Blocks.STONE);
    helper.setBlock(PANEL_POS, GameTestHelpers.wallMountedFacingNorth(controlPanel));
    helper.setBlock(BELL_POS, GameTestHelpers.wallMountedFacingNorth(alarmBell));
    assertPanelAndBellPowered(helper, false);
  }

  private static void assertPanelAndBellPowered(GameTestHelper helper, boolean powered) {
    assertPowered(helper, PANEL_POS, powered);
    assertPowered(helper, BELL_POS, powered);
  }

  private static void assertPowered(GameTestHelper helper, BlockPos blockPos, boolean powered) {
    helper.assertBlockProperty(blockPos, AbstractFireAlarmSignalBlock.POWERED, powered);
  }
}

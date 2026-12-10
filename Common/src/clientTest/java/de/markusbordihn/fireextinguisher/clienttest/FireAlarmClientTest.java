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

package de.markusbordihn.fireextinguisher.clienttest;

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.TestArea;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FireAlarmClientTest extends ClientTestBase {

  private static final int WALL_Z = 5;
  private static final int MOUNT_Y = GROUND_Y + 1;
  private static final int MOUNT_Z = WALL_Z - 1;
  private static final int SWITCH_X = -2;
  private static final int PANEL_X = 0;
  private static final int BELL_X = 3;
  private static final int LIGHT_X = 5;
  private static final int DETECTOR_X = 2;
  private static final int FIRE_X = DETECTOR_X + 1;
  private static final int SPRAY_TARGET_X = FIRE_X + 1;
  private static final int FLOOR_Z = 1;
  private static final String SWITCH = "fire_alarm_switch";
  private static final String PANEL = "fire_alarm_control_panel";
  private static final String BELL = "fire_alarm_bell";
  private static final String LIGHT = "fire_alarm_light";
  private static final String SMOKE_DETECTOR = "fire_alarm_smoke_detector";

  private static Until powered(int x, int y, int z, String blockId, boolean powered) {
    return Until.blockState(
        x, y, z, MOD_NAMESPACE + blockId, Map.of("powered", String.valueOf(powered)));
  }

  private static Until wallMountedPowered(int x, String blockId, boolean powered) {
    return powered(x, MOUNT_Y, MOUNT_Z, blockId, powered);
  }

  private static void buildWallWithPanelAndAlarms() {
    client.fill(TestArea.between(-4, GROUND_Y, WALL_Z, 6, MOUNT_Y, WALL_Z), "minecraft:stone");
    client.setBlock(PANEL_X, MOUNT_Y, MOUNT_Z, wallMountedFacingNorth(PANEL));
    client.setBlock(BELL_X, MOUNT_Y, MOUNT_Z, wallMountedFacingNorth(BELL));
    client.setBlock(LIGHT_X, MOUNT_Y, MOUNT_Z, wallMountedFacingNorth(LIGHT));
  }

  private static void useWallMountedBlock(int x) {
    client.teleport(x + 0.5, GROUND_Y, MOUNT_Z - 1.5, 0f, 0f);
    client.useOnBlock(x, MOUNT_Y, MOUNT_Z);
  }

  @Test
  @DisplayName("Pulling a fire alarm switch rings unwired alarms until the panel is reset")
  void pullingSwitchRingsUnwiredAlarmsUntilPanelReset() {
    enterTestArea(0f, 10f);
    buildWallWithPanelAndAlarms();
    client.setBlock(SWITCH_X, MOUNT_Y, MOUNT_Z, wallMountedFacingNorth(SWITCH));
    useWallMountedBlock(SWITCH_X);

    client.await(
        wallMountedPowered(SWITCH_X, SWITCH, true),
        wallMountedPowered(PANEL_X, PANEL, true),
        wallMountedPowered(BELL_X, BELL, true),
        wallMountedPowered(LIGHT_X, LIGHT, true));
    saveWorldScreenshot("alarm_triggered");

    useWallMountedBlock(PANEL_X);

    client.await(
        wallMountedPowered(SWITCH_X, SWITCH, false),
        wallMountedPowered(PANEL_X, PANEL, false),
        wallMountedPowered(BELL_X, BELL, false),
        wallMountedPowered(LIGHT_X, LIGHT, false));
  }

  @Test
  @DisplayName("A fire next to a smoke detector alarms the panel until the player puts it out")
  void smokeDetectorAlarmsPanelUntilFireIsPutOut() {
    enterTestArea(0f, 10f);
    buildWallWithPanelAndAlarms();
    client.setBlock(
        DETECTOR_X, GROUND_Y, FLOOR_Z, MOD_NAMESPACE + SMOKE_DETECTOR + "[face=floor,facing=north]");
    client.setBlock(SPRAY_TARGET_X, GROUND_Y, FLOOR_Z, "minecraft:stone");
    placeBurningNetherrack(FIRE_X, FLOOR_Z);

    client.await(
        powered(DETECTOR_X, GROUND_Y, FLOOR_Z, SMOKE_DETECTOR, true),
        wallMountedPowered(PANEL_X, PANEL, true),
        wallMountedPowered(BELL_X, BELL, true),
        wallMountedPowered(LIGHT_X, LIGHT, true));
    saveWorldScreenshot("smoke_detected");

    client.equip(FIRE_EXTINGUISHER);
    client.teleport(SPRAY_TARGET_X + 0.5, GROUND_Y, FLOOR_Z - 2.5, 0f, 30f);
    client.useOnBlock(SPRAY_TARGET_X, GROUND_Y, FLOOR_Z);

    client.await(
        Until.blockState(FIRE_X, GROUND_Y, FLOOR_Z, "minecraft:air"),
        powered(DETECTOR_X, GROUND_Y, FLOOR_Z, SMOKE_DETECTOR, false),
        wallMountedPowered(PANEL_X, PANEL, false),
        wallMountedPowered(BELL_X, BELL, false),
        wallMountedPowered(LIGHT_X, LIGHT, false));
  }
}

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

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.GameClient.HeldInput;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.Parameters;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FireHoseClientTest extends ClientTestBase {

  private static final String FIRE_HOSE = MOD_NAMESPACE + "fire_hose";
  private static final String FIRE_CABINET = MOD_NAMESPACE + "fire_cabinet";
  private static final String FIRE_HYDRANT = MOD_NAMESPACE + "fire_hydrant";
  private static final String FIRE_AXE = MOD_NAMESPACE + "fire_axe";
  private static final String FARMLAND = "minecraft:farmland";
  private static final String USE_BINDING = "key.use";
  private static final String SNEAK_BINDING = "key.sneak";
  private static final float LOOK_SOUTH = 0f;
  private static final float LOOK_STRAIGHT = 0f;
  private static final float LOOK_DOWN = 25f;
  private static final int CABINET_Y = GROUND_Y + 1;
  private static final int CABINET_Z = 2;
  private static final int HYDRANT_X = 2;
  private static final int HYDRANT_Z = 3;
  private static final int MODE_SWITCH_TICKS = 10;
  private static final int SPRAY_TICKS = 12;
  private static final int ITEM_RENDER_SIZE = 64;
  private static final Duration WELL_BEFORE_FIRE_BURNS_OUT = Duration.ofSeconds(3);

  private static void enterSceneWithHand(String perspective, float pitch) {
    enterTestArea(LOOK_SOUTH, pitch);
    client.renderSettings(
        Parameters.of("particles", "all").with("gui", true).with("perspective", perspective));
  }

  private static void placeCabinet() {
    client.setBlock(0, CABINET_Y, CABINET_Z + 1, "minecraft:stone_bricks");
    client.setBlock(0, CABINET_Y, CABINET_Z, FIRE_CABINET + "[facing=north]");
  }

  private static void awaitCabinet(boolean open, boolean hose) {
    client.await(
        Until.blockState(
            0,
            CABINET_Y,
            CABINET_Z,
            FIRE_CABINET,
            Map.of("open", String.valueOf(open), "hose", String.valueOf(hose))));
  }

  private static void stowInCabinet(String item) {
    client.equip(item);
    client.useOnBlock(0, CABINET_Y, CABINET_Z);
    client.await(Until.itemCount(item, 0));
  }

  private static void toggleCabinetDoor() {
    client.clearInventory();
    try (HeldInput sneak = client.holdBinding(SNEAK_BINDING)) {
      client.await(Until.ticksElapsed(2));
      client.useOnBlock(0, CABINET_Y, CABINET_Z);
    }
  }

  private static void connectHose() {
    client.setBlock(HYDRANT_X, GROUND_Y, HYDRANT_Z, FIRE_HYDRANT + "[facing=north]");
    client.equip(FIRE_HOSE);
    client.useOnBlock(HYDRANT_X, GROUND_Y, HYDRANT_Z);
    client.await(
        Until.blockState(HYDRANT_X, GROUND_Y, HYDRANT_Z, FIRE_HYDRANT, Map.of("hose", "true")));
  }

  private static void switchMode() {
    client.lookAtPoint(0.5, GROUND_Y + 2, 10);
    try (HeldInput sneak = client.holdBinding(SNEAK_BINDING)) {
      client.await(Until.ticksElapsed(2));
      client.useHeldItem();
    }
    client.await(Until.ticksElapsed(MODE_SWITCH_TICKS));
  }

  @Test
  @DisplayName("The cabinet shows the hose as a ring around the stored item")
  void cabinetShowsHoseAroundStoredItem() {
    enterSceneWithHand("first", LOOK_STRAIGHT);
    client.teleport(0.9, GROUND_Y, 0.4, LOOK_SOUTH + 10f, LOOK_STRAIGHT);
    placeCabinet();
    awaitCabinet(false, false);
    saveWorldScreenshot("cabinet_closed");

    toggleCabinetDoor();
    awaitCabinet(true, false);
    saveWorldScreenshot("cabinet_open_empty");

    stowInCabinet(FIRE_HOSE);
    awaitCabinet(false, true);
    toggleCabinetDoor();
    awaitCabinet(true, true);
    saveWorldScreenshot("cabinet_open_hose");

    stowInCabinet(FIRE_AXE);
    awaitCabinet(false, true);
    toggleCabinetDoor();
    awaitCabinet(true, true);
    saveWorldScreenshot("cabinet_open_hose_and_axe");
  }

  @Test
  @DisplayName("The item in the middle of the cabinet comes out before the hose")
  void cabinetReturnsItemBeforeHose() {
    enterSceneWithHand("first", LOOK_STRAIGHT);
    placeCabinet();
    stowInCabinet(FIRE_HOSE);
    stowInCabinet(FIRE_AXE);

    client.useOnBlock(0, CABINET_Y, CABINET_Z);
    client.await(Until.itemCount(FIRE_AXE, 1));
    awaitCabinet(true, true);

    client.clearInventory();
    client.useOnBlock(0, CABINET_Y, CABINET_Z);
    client.await(Until.itemCount(FIRE_HOSE, 1));
    awaitCabinet(true, false);
  }

  @Test
  @DisplayName("A connected hose is drawn between the hydrant and the player")
  void connectedHoseIsDrawnToPlayer() {
    enterSceneWithHand("back", LOOK_DOWN);
    connectHose();
    client.teleport(0.5, GROUND_Y, -1.5, LOOK_SOUTH, LOOK_DOWN);
    saveWorldScreenshot("hose_connected_behind");

    client.renderSettings(Parameters.of("perspective", "front"));
    saveWorldScreenshot("hose_connected_front");

    client.renderSettings(Parameters.of("perspective", "first"));
    client.teleport(1.2, GROUND_Y, 1, LOOK_SOUTH, LOOK_DOWN);
    client.lookAtPoint(HYDRANT_X + 0.5, GROUND_Y + 0.5, HYDRANT_Z);
    saveWorldScreenshot("hose_connected_first_person");
  }

  @Test
  @DisplayName("The jet puts out a fire six blocks away")
  void jetPutsOutDistantFire() {
    enterSceneWithHand("first", LOOK_STRAIGHT);
    connectHose();
    placeBurningNetherrack(0, 6);
    client.lookAtPoint(0.5, GROUND_Y + 0.5, 6.5);
    saveWorldScreenshot("nozzle_jet");

    try (HeldInput use = client.holdBinding(USE_BINDING)) {
      client.await(WELL_BEFORE_FIRE_BURNS_OUT, Until.blockState(0, GROUND_Y, 6, "minecraft:air"));
      client.await(Until.ticksElapsed(SPRAY_TICKS));
      saveWorldScreenshot("jet_in_use");
      client.renderSettings(Parameters.of("perspective", "back"));
      saveWorldScreenshot("jet_in_use_behind");
      client.renderSettings(Parameters.of("perspective", "front"));
      saveWorldScreenshot("jet_in_use_front");
    }
  }

  @Test
  @DisplayName("The spray waters dry farmland")
  void sprayWatersFarmland() {
    enterSceneWithHand("first", LOOK_DOWN);
    connectHose();
    for (int x = -1; x <= 1; x++) {
      for (int z = 3; z <= 5; z++) {
        client.setBlock(x, PLATFORM_Y, z, FARMLAND + "[moisture=0]");
        client.setBlock(x, GROUND_Y, z, "minecraft:wheat[age=3]");
      }
    }
    switchMode();
    client.lookAtPoint(0.5, GROUND_Y, 4.5);
    saveWorldScreenshot("nozzle_spray");

    try (HeldInput use = client.holdBinding(USE_BINDING)) {
      client.await(Until.blockState(0, PLATFORM_Y, 4, FARMLAND, Map.of("moisture", "7")));
      client.await(Until.ticksElapsed(SPRAY_TICKS));
      saveWorldScreenshot("spray_in_use");
      client.renderSettings(Parameters.of("perspective", "back"));
      saveWorldScreenshot("spray_in_use_behind");
    }
  }

  @Test
  @DisplayName("Hose and cabinet have an inventory icon")
  void hoseAndCabinetHaveInventoryIcon() {
    client.saveItemRender("icon_fire_hose", FIRE_HOSE, ITEM_RENDER_SIZE);
    client.saveItemRender("icon_fire_cabinet", FIRE_CABINET, ITEM_RENDER_SIZE);
  }
}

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

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.GameClient.TemporaryChange;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.GameMode;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.Parameters;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FireExtinguisherClientTest extends ClientTestBase {

  private static final String FIRE_AXE = MOD_NAMESPACE + "fire_axe";
  private static final float LOOK_SOUTH = 0f;
  private static final float LOOK_DOWN_AT_WALL = 20f;
  private static final float LOOK_AT_SKY = -90f;
  private static final Duration WELL_BEFORE_FIRE_BURNS_OUT = Duration.ofSeconds(2);
  private static final int REFILL_COOLDOWN_TICKS = 20;

  @Test
  @DisplayName("Spraying at a wall puts out the fire next to it and costs one durability")
  void sprayingAtWallPutsOutFireNextToIt() {
    enterTestArea(LOOK_SOUTH, LOOK_DOWN_AT_WALL);
    client.renderSettings(Parameters.of("particles", "all"));
    client.setBlock(0, GROUND_Y, 3, "minecraft:stone");
    placeBurningNetherrack(1, 3);

    try (TemporaryChange survival = client.setGameMode(GameMode.SURVIVAL)) {
      client.equip(FIRE_EXTINGUISHER);
      client.useOnBlock(0, GROUND_Y, 3);

      client.await(WELL_BEFORE_FIRE_BURNS_OUT, Until.blockState(1, GROUND_Y, 3, "minecraft:air"));
      saveWorldScreenshot("spray");
      client.awaitValue(
          "one point of fire extinguisher damage",
          () -> damageOf(FIRE_EXTINGUISHER),
          damage -> damage == 1L);
    }
  }

  @Test
  @DisplayName("Using the extinguisher on yourself puts out a burning player")
  void usingExtinguisherPutsOutBurningPlayer() {
    enterTestArea(LOOK_SOUTH, LOOK_AT_SKY);
    placeBurningNetherrack(4, 0);

    try (TemporaryChange survival = client.setGameMode(GameMode.SURVIVAL)) {
      client.equip(FIRE_EXTINGUISHER);
      client.teleport(4.5, GROUND_Y, 0.5, LOOK_SOUTH, LOOK_AT_SKY);
      client.await(Until.playerOnFire(true));
      client.teleport(0.5, GROUND_Y, 0.5, LOOK_SOUTH, LOOK_AT_SKY);

      client.useHeldItem();

      client.await(WELL_BEFORE_FIRE_BURNS_OUT, Until.playerOnFire(false));
    }
  }

  @Test
  @DisplayName("Using the fire axe on a block puts out the fire around it")
  void fireAxePutsOutFireAroundTargetedBlock() {
    enterTestArea(LOOK_SOUTH, LOOK_DOWN_AT_WALL);
    client.setBlock(0, GROUND_Y, 3, "minecraft:stone");
    placeBurningNetherrack(1, 3);

    try (TemporaryChange survival = client.setGameMode(GameMode.SURVIVAL)) {
      client.equip(FIRE_AXE);
      client.useOnBlock(0, GROUND_Y, 3);

      client.await(WELL_BEFORE_FIRE_BURNS_OUT, Until.blockState(1, GROUND_Y, 3, "minecraft:air"));
      client.awaitValue(
          "one point of fire axe damage", () -> damageOf(FIRE_AXE), damage -> damage == 1L);
    }
  }

  @Test
  @DisplayName("Using a half empty fire extinguisher on a fire hydrant refills it")
  void fireHydrantRefillsUsedFireExtinguisher() {
    enterTestArea(LOOK_SOUTH, LOOK_DOWN_AT_WALL);
    client.setBlock(0, GROUND_Y, 2, MOD_NAMESPACE + "fire_hydrant");
    client.setItemInSlot(0, HALF_EMPTY_FIRE_EXTINGUISHER, 1);
    client.equip(FIRE_EXTINGUISHER);

    client.useOnBlock(0, GROUND_Y, 2);

    client.awaitValue(
        "a refilled fire extinguisher", () -> damageOf(FIRE_EXTINGUISHER), damage -> damage == 0L);
    client.await(Until.ticksElapsed(REFILL_COOLDOWN_TICKS));
  }
}

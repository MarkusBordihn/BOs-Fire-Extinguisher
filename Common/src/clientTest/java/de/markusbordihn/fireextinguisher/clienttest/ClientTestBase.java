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

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.GameClientBuilder;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.GameClientExtension;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.Parameters;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.TestArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.RegisterExtension;

abstract class ClientTestBase {

  static final String MOD_NAMESPACE = "fire_extinguisher:";
  static final String FIRE_EXTINGUISHER = MOD_NAMESPACE + "fire_extinguisher";
  static final String HALF_EMPTY_FIRE_EXTINGUISHER = FIRE_EXTINGUISHER + "{Damage:64}";
  static final String FIRE = "minecraft:fire";
  static final String NETHERRACK = "minecraft:netherrack";
  static final int PLATFORM_Y = 100;
  static final int GROUND_Y = PLATFORM_Y + 1;

  @RegisterExtension
  static final GameClientExtension client =
      GameClientExtension.shared(ClientTestBase::configureLaunch);

  private static final String SUITE_NAME = "Fire Extinguisher";
  private static final long NOON = 6000L;
  private static final int TICKS_UNTIL_CHANGED_SECTION_IS_QUEUED = 2;
  private static final TestArea PLATFORM = TestArea.between(-8, PLATFORM_Y, -4, 8, PLATFORM_Y, 10);

  private static GameClientBuilder configureLaunch(GameClientBuilder builder) {
    return builder
        .withSuiteName(SUITE_NAME)
        .withWindowSize(1280, 720)
        .withGuiScale(2)
        .withAllowedCommands("recipe")
        .withWorld()
        .withRenderProfile(
            Parameters.of("preset", "deterministic")
                .with("dayTime", NOON)
                .with("weather", "clear")
                .with("hud", "hidden"))
        .withLayoutChecksOnScreenshot();
  }

  static void enterTestArea(float yaw, float pitch) {
    client.fill(PLATFORM, "minecraft:stone");
    client.teleport(0.5, GROUND_Y, 0.5, yaw, pitch);
  }

  static String wallMountedFacingNorth(String blockId) {
    return MOD_NAMESPACE + blockId + "[face=wall,facing=north]";
  }

  static void placeBurningNetherrack(int x, int z) {
    client.setBlock(x, PLATFORM_Y, z, NETHERRACK);
    client.setBlock(x, GROUND_Y, z, FIRE);
    client.await(Until.blockState(x, GROUND_Y, z, FIRE));
  }

  static void saveWorldScreenshot(String name) {
    client.await(Until.ticksElapsed(TICKS_UNTIL_CHANGED_SECTION_IS_QUEUED), Until.chunksRendered());
    client.saveScreenshot(name);
  }

  static long damageOf(String item) {
    return client.itemStacks(item).get(0).damage();
  }

  @AfterEach
  void resetScene() {
    client.resetScene();
  }
}

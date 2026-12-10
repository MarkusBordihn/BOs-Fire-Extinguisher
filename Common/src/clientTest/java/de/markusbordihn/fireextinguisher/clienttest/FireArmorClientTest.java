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
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FireArmorClientTest extends ClientTestBase {

  private static final int FEET_SLOT = 36;
  private static final int LEGS_SLOT = 37;
  private static final int CHEST_SLOT = 38;
  private static final int HEAD_SLOT = 39;
  private static final String FIRE_RESISTANCE = "minecraft:fire_resistance";
  private static final String SLOWNESS = "minecraft:slowness";
  private static final float FULL_HEALTH = 20f;
  private static final Duration STANDING_IN_FIRE = Duration.ofSeconds(3);

  private static void wearFireArmor(String suffix) {
    client.setItemInSlot(FEET_SLOT, MOD_NAMESPACE + "fire_boots" + suffix, 1);
    client.setItemInSlot(LEGS_SLOT, MOD_NAMESPACE + "fire_leggings" + suffix, 1);
    client.setItemInSlot(CHEST_SLOT, MOD_NAMESPACE + "fire_chestplate" + suffix, 1);
    client.setItemInSlot(HEAD_SLOT, MOD_NAMESPACE + "fire_helmet" + suffix, 1);
  }

  @Test
  @DisplayName("Heavy fire armor grants fire resistance and slows the player down")
  void heavyFireArmorProtectsFromFireAndSlowsDown() {
    enterTestArea(0f, 0f);
    placeBurningNetherrack(3, 0);

    try (TemporaryChange survival = client.setGameMode(GameMode.SURVIVAL)) {
      wearFireArmor("");
      client.await(Until.playerEffect(FIRE_RESISTANCE), Until.playerEffect(SLOWNESS));

      client.teleport(3.5, GROUND_Y, 0.5);
      client.await(Until.playerOnFire(true));
      client.assertNever(STANDING_IN_FIRE, Until.not(Until.healthAtLeast(FULL_HEALTH)));

      client.setBlock(3, GROUND_Y, 0, "minecraft:air");
      client.teleport(0.5, GROUND_Y, 0.5);
      client.await(Until.playerOnFire(false));
    }
  }

  @Test
  @DisplayName("Light fire armor grants fire resistance without slowing the player down")
  void lightFireArmorProtectsFromFireWithoutSlowdown() {
    enterTestArea(0f, 0f);

    try (TemporaryChange survival = client.setGameMode(GameMode.SURVIVAL)) {
      wearFireArmor("_light");
      client.await(Until.playerEffect(FIRE_RESISTANCE));
      client.assertState(Until.playerEffectAbsent(SLOWNESS));
    }
  }
}

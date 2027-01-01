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
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BlockRenderClientTest extends ClientTestBase {

  private static final int BLOCKS_PER_ROW = 14;
  private static final int WALL_Z = 5;
  private static final int BLOCK_Z = WALL_Z - 1;
  private static final int RENDER_TICKS = 40;
  private static final List<String> BLOCK_IDS =
      List.of(
          "exit_sign",
          "exit_sign_left",
          "exit_sign_left_down",
          "exit_sign_left_up",
          "exit_sign_plain_left",
          "exit_sign_plain_right",
          "exit_sign_right",
          "exit_sign_right_down",
          "exit_sign_right_up",
          "fire_extinguisher_sign",
          "fire_extinguisher_sign_left",
          "fire_extinguisher_sign_right",
          "fire_alarm_bell",
          "fire_alarm_control_panel",
          "fire_alarm_light",
          "fire_alarm_siren",
          "fire_alarm_smoke_detector",
          "fire_alarm_smoke_detector_silent",
          "fire_alarm_switch",
          "fire_alarm_switch_eu",
          "fire_alarm_switch_jp",
          "fire_cabinet",
          "fire_extinguisher",
          "fire_extinguisher_copper",
          "fire_hydrant",
          "fire_pole",
          "fire_sprinkler");

  @Test
  @DisplayName("All fire extinguisher blocks render in view without crashing the client")
  void allBlocksRenderInView() {
    enterTestArea(0f, 10f);
    int firstX = -BLOCKS_PER_ROW / 2;
    client.fill(
        TestArea.between(firstX - 1, GROUND_Y, WALL_Z, firstX + BLOCKS_PER_ROW, GROUND_Y + 3, WALL_Z),
        "minecraft:stone");
    for (int i = 0; i < BLOCK_IDS.size(); i++) {
      int y = GROUND_Y + 2 * (i / BLOCKS_PER_ROW);
      client.setBlock(firstX + i % BLOCKS_PER_ROW, y, BLOCK_Z, MOD_NAMESPACE + BLOCK_IDS.get(i));
    }
    client.teleport(0.5, GROUND_Y, -3.5, 0f, 10f);

    client.await(Until.ticksElapsed(RENDER_TICKS), Until.chunksRendered());
    client.saveScreenshot("all_blocks");
  }

  @Test
  @DisplayName("Hanging exit signs show their chains")
  void hangingExitSignShowsChains() {
    enterTestArea(0f, 0f);
    client.setBlock(0, GROUND_Y + 2, 2, "minecraft:stone");
    client.setBlock(0, GROUND_Y + 1, 2, MOD_NAMESPACE + "exit_sign[face=ceiling,facing=north]");
    saveWorldScreenshot("hanging_exit_sign");
  }
}

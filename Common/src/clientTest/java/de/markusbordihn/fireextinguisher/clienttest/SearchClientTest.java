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

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.By;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.Parameters;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.api.GuiSlot;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.api.Window;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SearchClientTest extends ClientTestBase {

  private static final String WORD_ONLY_IN_FIRE_EXTINGUISHER_TOOLTIP = "freeze";
  private static final int CRAFTING_RESULT_SLOT = 0;
  private static final List<String> FIRE_EXTINGUISHER_INGREDIENTS =
      List.of(
          "minecraft:lever",
          "minecraft:gold_ingot",
          "minecraft:red_dye",
          "minecraft:water_bucket",
          "minecraft:iron_ingot",
          "minecraft:iron_ingot",
          "minecraft:iron_ingot",
          "minecraft:iron_ingot");

  // RecipeBookComponent.initVisuals lays the book out around the screen center.
  private static final int RECIPE_SEARCH_FROM_CENTER_X = -95;
  private static final int RECIPE_SEARCH_FROM_CENTER_Y = -63;
  private static final int RECIPE_CRAFTABLE_FILTER_FROM_CENTER_X = -37;
  private static final int RECIPE_CRAFTABLE_FILTER_FROM_CENTER_Y = -63;
  private static final int FIRST_RECIPE_FROM_CENTER_X = -137;
  private static final int FIRST_RECIPE_FROM_CENTER_Y = -40;

  private static final Set<String> ALL_MOD_ITEMS =
      Set.of(
          "exit_sign",
          "exit_sign_left",
          "exit_sign_left_down",
          "exit_sign_left_up",
          "exit_sign_plain_left",
          "exit_sign_plain_right",
          "exit_sign_right",
          "exit_sign_right_down",
          "exit_sign_right_up",
          "fire_alarm_bell",
          "fire_alarm_control_panel",
          "fire_alarm_light",
          "fire_alarm_siren",
          "fire_alarm_smoke_detector",
          "fire_alarm_smoke_detector_silent",
          "fire_alarm_switch",
          "fire_alarm_switch_eu",
          "fire_alarm_switch_jp",
          "fire_axe",
          "fire_boots",
          "fire_boots_light",
          "fire_cabinet",
          "fire_chestplate",
          "fire_chestplate_light",
          "fire_extinguisher",
          "fire_extinguisher_copper",
          "fire_extinguisher_sign",
          "fire_extinguisher_sign_left",
          "fire_extinguisher_sign_right",
          "fire_helmet",
          "fire_helmet_light",
          "fire_hose",
          "fire_hydrant",
          "fire_leggings",
          "fire_leggings_light",
          "fire_pole",
          "fire_sprinkler");

  private static boolean holdsFireExtinguisher(GuiSlot slot) {
    return slot.item() != null && FIRE_EXTINGUISHER.equals(slot.item().item());
  }

  private static Set<String> modItemsInMenu() {
    return client.menuSlots().stream()
        .filter(slot -> slot.item() != null && slot.item().item().startsWith(MOD_NAMESPACE))
        .map(slot -> slot.item().item().substring(MOD_NAMESPACE.length()))
        .collect(Collectors.toSet());
  }

  private static void clickFromCenter(int offsetX, int offsetY) {
    Window window = client.state().screenGet().window();
    long x = window.guiWidth() / 2 + offsetX;
    long y = window.guiHeight() / 2 + offsetY;
    client
        .input()
        .mouseButton(
            Parameters.of("button", "left").with("action", "click").with("x", x).with("y", y));
    client.await(Until.ticksElapsed(2));
  }

  @Test
  @DisplayName("Creative search finds the fire extinguisher by a word of its tooltip")
  void creativeSearchFindsFireExtinguisherByTooltip() {
    client.pressBindingAndAwaitScreen("key.inventory");
    client.pressBinding("key.chat");
    client.type(By.role("editbox"), WORD_ONLY_IN_FIRE_EXTINGUISHER_TOOLTIP, true);

    client.awaitValue(
        "the fire extinguisher among the creative search results",
        () -> client.menuSlots().stream().anyMatch(SearchClientTest::holdsFireExtinguisher),
        found -> found);
    client.saveScreenshot("creative_search");
  }

  @Test
  @DisplayName("Every fire extinguisher item is listed in the creative inventory")
  void everyModItemIsListedInCreativeInventory() {
    client.pressBindingAndAwaitScreen("key.inventory");
    client.pressBinding("key.chat");
    client.type(By.role("editbox"), MOD_NAMESPACE, true);

    client.awaitValue(
        "all " + ALL_MOD_ITEMS.size() + " fire extinguisher items in the creative search",
        SearchClientTest::modItemsInMenu,
        listedItems -> listedItems.containsAll(ALL_MOD_ITEMS));
    client.saveScreenshot("creative_mod_items");
  }

  @Test
  @DisplayName("Recipe book search finds the fire extinguisher and fills the crafting grid (#15)")
  void recipeBookSearchFindsFireExtinguisher() {
    enterTestArea(0f, 30f);
    client.runCommand("recipe give @s *");
    for (String ingredient : FIRE_EXTINGUISHER_INGREDIENTS) {
      client.giveItem(ingredient);
    }
    client.setBlock(0, GROUND_Y, 2, "minecraft:crafting_table");
    client.openBlockScreen(0, GROUND_Y, 2);
    client.click(By.role("button"));
    client.await(Until.ticksElapsed(2));
    clickFromCenter(RECIPE_CRAFTABLE_FILTER_FROM_CENTER_X, RECIPE_CRAFTABLE_FILTER_FROM_CENTER_Y);
    clickFromCenter(RECIPE_SEARCH_FROM_CENTER_X, RECIPE_SEARCH_FROM_CENTER_Y);
    client.input().text(Parameters.of("text", "extinguisher"));
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot("recipe_book_search");

    clickFromCenter(FIRST_RECIPE_FROM_CENTER_X, FIRST_RECIPE_FROM_CENTER_Y);

    client.awaitValue(
        "the fire extinguisher in the crafting result slot",
        () -> holdsFireExtinguisher(client.menuSlot(CRAFTING_RESULT_SLOT)),
        found -> found);
  }
}

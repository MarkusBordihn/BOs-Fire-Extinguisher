/*
 * Copyright 2024 Markus Bordihn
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

import de.markusbordihn.fireextinguisher.item.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

@SuppressWarnings("unused")
public class ModItemsTest {

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireAxeItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_AXE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireHelmetItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_HELMET);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireChestplateItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_CHESTPLATE);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireLeggingsItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_LEGGINGS);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireBootsItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_BOOTS);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireHelmetLightItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_HELMET_LIGHT);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireChestplateLightItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_CHESTPLATE_LIGHT);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireLeggingsLightItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_LEGGINGS_LIGHT);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireBootsLightItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_BOOTS_LIGHT);
    helper.succeed();
  }

  @GameTest(structure = "fire_extinguisher:gametest.1x1x1")
  public void testFireHoseItem(GameTestHelper helper) {
    ModItemsTestHelper.testModItem(helper, ModItems.FIRE_HOSE);
    helper.succeed();
  }
}

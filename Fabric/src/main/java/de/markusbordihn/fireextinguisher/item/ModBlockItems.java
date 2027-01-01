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

package de.markusbordihn.fireextinguisher.item;

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.ExitSign;
import de.markusbordihn.fireextinguisher.block.ExitSignBlocks;
import de.markusbordihn.fireextinguisher.block.FireAlarmBlocks;
import de.markusbordihn.fireextinguisher.block.FireAlarmSwitchBlock;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherBlocks;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherSign;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherSignBlocks;
import de.markusbordihn.fireextinguisher.block.FireStationBlocks;
import de.markusbordihn.fireextinguisher.blockitem.ExitSignBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmBellBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmControlPanelBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmLightBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmSirenBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmSmokeDetectorBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireAlarmSwitchBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireCabinetBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireExtinguisherBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireExtinguisherSignBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireHydrantBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FirePoleBlockItem;
import de.markusbordihn.fireextinguisher.blockitem.FireSprinklerBlockItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModBlockItems {

  private static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  public static Item FIRE_EXTINGUISHER;
  public static Item FIRE_EXTINGUISHER_COPPER;
  public static Item FIRE_SPRINKLER;
  public static Item FIRE_ALARM_SWITCH;
  public static Item FIRE_ALARM_SWITCH_EU;
  public static Item FIRE_ALARM_SWITCH_JP;
  public static Item FIRE_ALARM_CONTROL_PANEL;
  public static Item FIRE_ALARM_LIGHT;
  public static Item FIRE_ALARM_BELL;
  public static Item FIRE_ALARM_SIREN;
  public static Item FIRE_ALARM_SMOKE_DETECTOR;
  public static Item FIRE_ALARM_SMOKE_DETECTOR_SILENT;
  public static Item FIRE_EXTINGUISHER_SIGN;
  public static Item FIRE_EXTINGUISHER_SIGN_LEFT;
  public static Item FIRE_EXTINGUISHER_SIGN_RIGHT;
  public static Item EXIT_SIGN;
  public static Item EXIT_SIGN_LEFT;
  public static Item EXIT_SIGN_LEFT_DOWN;
  public static Item EXIT_SIGN_LEFT_UP;
  public static Item EXIT_SIGN_RIGHT;
  public static Item EXIT_SIGN_RIGHT_DOWN;
  public static Item EXIT_SIGN_RIGHT_UP;
  public static Item EXIT_SIGN_PLAIN_LEFT;
  public static Item EXIT_SIGN_PLAIN_RIGHT;
  public static Item FIRE_POLE;
  public static Item FIRE_HYDRANT;
  public static Item FIRE_CABINET;

  protected ModBlockItems() {}

  public static void registerModBlockItems() {
    log.info("- {} Fire Extinguisher Block Items ...", Constants.LOG_REGISTER_PREFIX);
    FIRE_EXTINGUISHER =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireExtinguisherBlockItem.NAME,
            new FireExtinguisherBlockItem(FireExtinguisherBlocks.FIRE_EXTINGUISHER));
    FIRE_EXTINGUISHER_COPPER =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireExtinguisherBlockItem.NAME + "_copper",
            new FireExtinguisherBlockItem(FireExtinguisherBlocks.FIRE_EXTINGUISHER_COPPER));

    log.info("- {} Fire Alarm Block Items ...", Constants.LOG_REGISTER_PREFIX);
    FIRE_SPRINKLER =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireSprinklerBlockItem.NAME,
            new FireSprinklerBlockItem(FireAlarmBlocks.FIRE_SPRINKLER));
    FIRE_ALARM_SWITCH =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSwitchBlockItem.NAME,
            new FireAlarmSwitchBlockItem(FireAlarmBlocks.FIRE_ALARM_SWITCH));
    FIRE_ALARM_SWITCH_EU =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSwitchBlock.NAME_EU,
            new FireAlarmSwitchBlockItem(FireAlarmBlocks.FIRE_ALARM_SWITCH_EU));
    FIRE_ALARM_SWITCH_JP =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSwitchBlock.NAME_JP,
            new FireAlarmSwitchBlockItem(FireAlarmBlocks.FIRE_ALARM_SWITCH_JP));
    FIRE_ALARM_CONTROL_PANEL =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmControlPanelBlockItem.NAME,
            new FireAlarmControlPanelBlockItem(FireAlarmBlocks.FIRE_ALARM_CONTROL_PANEL));
    FIRE_ALARM_LIGHT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmLightBlockItem.NAME,
            new FireAlarmLightBlockItem(FireAlarmBlocks.FIRE_ALARM_LIGHT));
    FIRE_ALARM_BELL =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmBellBlockItem.NAME,
            new FireAlarmBellBlockItem(FireAlarmBlocks.FIRE_ALARM_BELL));
    FIRE_ALARM_SIREN =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSirenBlockItem.NAME,
            new FireAlarmSirenBlockItem(FireAlarmBlocks.FIRE_ALARM_SIREN));
    FIRE_ALARM_SMOKE_DETECTOR =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSmokeDetectorBlockItem.NAME,
            new FireAlarmSmokeDetectorBlockItem(FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR));
    FIRE_ALARM_SMOKE_DETECTOR_SILENT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireAlarmSmokeDetectorBlockItem.NAME + "_silent",
            new FireAlarmSmokeDetectorBlockItem(FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR_SILENT));

    log.info("- {} Fire Extinguisher Sign Block Items ...", Constants.LOG_REGISTER_PREFIX);
    FIRE_EXTINGUISHER_SIGN =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireExtinguisherSign.NAME,
            new FireExtinguisherSignBlockItem(
                FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN, new Item.Properties()));
    FIRE_EXTINGUISHER_SIGN_LEFT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireExtinguisherSign.NAME + "_left",
            new FireExtinguisherSignBlockItem(
                FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_LEFT, new Item.Properties()));
    FIRE_EXTINGUISHER_SIGN_RIGHT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireExtinguisherSign.NAME + "_right",
            new FireExtinguisherSignBlockItem(
                FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_RIGHT, new Item.Properties()));

    log.info("{} Exit Sign Block Items ...", Constants.LOG_SUB_REGISTER_PREFIX);
    EXIT_SIGN =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME,
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN, new Item.Properties()));
    EXIT_SIGN_LEFT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_left",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_LEFT, new Item.Properties()));
    EXIT_SIGN_LEFT_DOWN =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_left_down",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_LEFT_DOWN, new Item.Properties()));
    EXIT_SIGN_LEFT_UP =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_left_up",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_LEFT_UP, new Item.Properties()));
    EXIT_SIGN_RIGHT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_right",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_RIGHT, new Item.Properties()));
    EXIT_SIGN_RIGHT_DOWN =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_right_down",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_RIGHT_DOWN, new Item.Properties()));
    EXIT_SIGN_RIGHT_UP =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_right_up",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_RIGHT_UP, new Item.Properties()));
    EXIT_SIGN_PLAIN_LEFT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_plain_left",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_PLAIN_LEFT, new Item.Properties()));
    EXIT_SIGN_PLAIN_RIGHT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + ExitSign.NAME + "_plain_right",
            new ExitSignBlockItem(ExitSignBlocks.EXIT_SIGN_PLAIN_RIGHT, new Item.Properties()));

    log.info("{} Fire Station Block Items ...", Constants.LOG_SUB_REGISTER_PREFIX);
    FIRE_POLE =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FirePoleBlockItem.NAME,
            new FirePoleBlockItem(FireStationBlocks.FIRE_POLE));
    FIRE_HYDRANT =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireHydrantBlockItem.NAME,
            new FireHydrantBlockItem(FireStationBlocks.FIRE_HYDRANT));
    FIRE_CABINET =
        Registry.register(
            BuiltInRegistries.ITEM,
            Constants.MOD_ID_PREFIX + FireCabinetBlockItem.NAME,
            new FireCabinetBlockItem(FireStationBlocks.FIRE_CABINET));
  }
}

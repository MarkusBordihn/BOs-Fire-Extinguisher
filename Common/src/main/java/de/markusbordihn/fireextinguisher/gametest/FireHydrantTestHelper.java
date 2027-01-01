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

import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FireHydrantTestHelper {

  private static final BlockPos HYDRANT_POS = new BlockPos(1, 1, 1);
  private static final int USED_DAMAGE_VALUE = 100;

  private FireHydrantTestHelper() {}

  public static void testRefillsUsedFireExtinguisher(
      GameTestHelper helper, Block fireHydrant, Item fireExtinguisher) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    ItemStack itemStack = new ItemStack(fireExtinguisher);
    itemStack.setDamageValue(USED_DAMAGE_VALUE);
    Player player = playerHolding(helper, itemStack);
    ItemInteractionResult result = useHydrant(helper, player, itemStack);
    helper.assertTrue(result.consumesAction(), "Fire hydrant ignored the fire extinguisher");
    helper.assertTrue(itemStack.getDamageValue() == 0, "Fire extinguisher was not refilled");
  }

  public static void testRefillCanBeDisabled(
      GameTestHelper helper, Block fireHydrant, Item fireExtinguisher) {
    boolean refillEnabled = FireExtinguisherConfig.fireHydrantRefillEnabled;
    try {
      FireExtinguisherConfig.fireHydrantRefillEnabled = false;
      helper.setBlock(HYDRANT_POS, fireHydrant);
      ItemStack itemStack = new ItemStack(fireExtinguisher);
      itemStack.setDamageValue(USED_DAMAGE_VALUE);
      Player player = playerHolding(helper, itemStack);
      ItemInteractionResult result = useHydrant(helper, player, itemStack);
      helper.assertTrue(
          result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
          "Disabled fire hydrant still reacted");
      helper.assertTrue(
          itemStack.getDamageValue() == USED_DAMAGE_VALUE,
          "Disabled fire hydrant still refilled the fire extinguisher");
    } finally {
      FireExtinguisherConfig.fireHydrantRefillEnabled = refillEnabled;
    }
  }

  public static void testIgnoresOtherItems(GameTestHelper helper, Block fireHydrant) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    ItemStack itemStack = new ItemStack(Items.STICK);
    Player player = playerHolding(helper, itemStack);
    ItemInteractionResult result = useHydrant(helper, player, itemStack);
    helper.assertTrue(
        result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
        "Fire hydrant reacted to a stick");
  }

  public static void testFillsBucketFromStack(GameTestHelper helper, Block fireHydrant) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    ItemStack buckets = new ItemStack(Items.BUCKET, 16);
    Player player = playerHolding(helper, buckets);
    ItemInteractionResult result = useHydrant(helper, player, buckets);
    helper.assertTrue(result.consumesAction(), "Fire hydrant ignored the bucket");
    helper.assertTrue(
        player.getInventory().countItem(Items.BUCKET) == 15, "Expected 15 empty buckets");
    helper.assertTrue(
        player.getInventory().countItem(Items.WATER_BUCKET) == 1, "Expected one water bucket");
  }

  public static void testFillsBottle(GameTestHelper helper, Block fireHydrant) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    ItemStack emptyBottle = new ItemStack(Items.GLASS_BOTTLE);
    Player player = playerHolding(helper, emptyBottle);
    useHydrant(helper, player, emptyBottle);
    ItemStack filledBottle = player.getMainHandItem();
    helper.assertTrue(
        filledBottle.is(Items.POTION)
            && filledBottle
                .getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                .is(Potions.WATER),
        "Expected a water bottle but found " + filledBottle);
  }

  public static void testWaterSourceCanBeDisabled(GameTestHelper helper, Block fireHydrant) {
    boolean waterSourceEnabled = FireExtinguisherConfig.fireHydrantWaterSourceEnabled;
    try {
      FireExtinguisherConfig.fireHydrantWaterSourceEnabled = false;
      helper.setBlock(HYDRANT_POS, fireHydrant);
      ItemStack bucket = new ItemStack(Items.BUCKET);
      Player player = playerHolding(helper, bucket);
      helper.assertTrue(
          useHydrant(helper, player, bucket)
              == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
          "Disabled water source still filled the bucket");
    } finally {
      FireExtinguisherConfig.fireHydrantWaterSourceEnabled = waterSourceEnabled;
    }
  }

  private static Player playerHolding(GameTestHelper helper, ItemStack itemStack) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
    return player;
  }

  private static ItemInteractionResult useHydrant(
      GameTestHelper helper, Player player, ItemStack itemStack) {
    BlockPos absolutePos = helper.absolutePos(HYDRANT_POS);
    return helper
        .getBlockState(HYDRANT_POS)
        .useItemOn(
            itemStack,
            helper.getLevel(),
            player,
            InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false));
  }
}

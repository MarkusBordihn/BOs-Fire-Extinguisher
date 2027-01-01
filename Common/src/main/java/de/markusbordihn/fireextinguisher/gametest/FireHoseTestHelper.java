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

package de.markusbordihn.fireextinguisher.gametest;

import de.markusbordihn.fireextinguisher.block.FireHydrantBlock;
import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import de.markusbordihn.fireextinguisher.data.FireHoseConnection;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FireHoseTestHelper {

  public static final int TIMEOUT_TICKS = 100;

  private static final BlockPos HYDRANT_POS = new BlockPos(1, 1, 1);
  private static final BlockPos TARGET_POS = new BlockPos(1, 1, 1);
  private static final BlockPos CORNER_POS = new BlockPos(0, 1, 0);
  private static final BlockPos OPPOSITE_CORNER_POS = new BlockPos(2, 1, 2);
  private static final int HELD_TICKS = 45;
  private static final int BURNING_TICKS = 100;
  private static final int GROWTH_PULSES = 400;

  private FireHoseTestHelper() {}

  public static void testConnectsAndDisconnects(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player player = playerHolding(helper, fireHose);
    InteractionResult result = useHydrant(helper, player);
    helper.assertTrue(result.consumesAction(), "Fire hydrant ignored the fire hose");
    assertConnected(helper, player, true);

    useHydrant(helper, player);
    assertConnected(helper, player, true);

    removeCooldown(player);
    useHydrant(helper, player);
    assertConnected(helper, player, false);
  }

  public static void testSneakingConnects(GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player player = playerHolding(helper, fireHose);
    player.setShiftKeyDown(true);
    fireHose.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hydrantHit(helper)));
    assertConnected(helper, player, true);
  }

  public static void testHoldsUntilLengthIsExceeded(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    helper.setBlock(CORNER_POS.below(), Blocks.STONE);
    Player player = playerHolding(helper, fireHose);
    player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(CORNER_POS)));
    helper.getLevel().addFreshEntity(player);
    useHydrant(helper, player);
    helper
        .startSequence()
        .thenExecuteAfter(
            HELD_TICKS,
            () -> {
              assertConnected(helper, player, true);
              player.setPos(player.position().add(0, FireExtinguisherConfig.fireHoseLength + 4, 0));
            })
        .thenExecuteAfter(
            2,
            () -> {
              assertConnected(helper, player, false);
              helper.assertTrue(
                  player.getMainHandItem().is(fireHose), "Fire hose was lost when it came off");
              player.discard();
            })
        .thenSucceed();
  }

  public static void testRejectsSecondPlayer(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player firstPlayer = playerHolding(helper, fireHose);
    helper.getLevel().addFreshEntity(firstPlayer);
    useHydrant(helper, firstPlayer);
    Player secondPlayer = playerHolding(helper, fireHose);
    useHydrant(helper, secondPlayer);
    helper.assertTrue(
        FireHoseItem.getConnection(secondPlayer.getMainHandItem()).isEmpty(),
        "Second player connected to a fire hydrant in use");
    assertConnected(helper, firstPlayer, true);

    firstPlayer.discard();
    removeCooldown(secondPlayer);
    useHydrant(helper, secondPlayer);
    assertConnected(helper, secondPlayer, true);
  }

  public static void testDisconnectsOutsideOfHands(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player player = playerHolding(helper, fireHose);
    ItemStack itemStack = player.getMainHandItem();
    useHydrant(helper, player);

    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    player.setItemInHand(InteractionHand.OFF_HAND, itemStack);
    fireHose.inventoryTick(itemStack, helper.getLevel(), player, EquipmentSlot.OFFHAND);
    helper.assertTrue(
        FireHoseItem.getConnection(itemStack).isPresent(), "Offhand disconnected the fire hose");

    player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
    fireHose.inventoryTick(itemStack, helper.getLevel(), player, null);
    helper.assertTrue(
        FireHoseItem.getConnection(itemStack).isEmpty(), "Stored fire hose is still connected");
    helper.assertBlockProperty(HYDRANT_POS, FireHydrantBlock.HOSE, false);
  }

  public static void testDisconnectsFromMissingHydrant(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player player = playerHolding(helper, fireHose);
    useHydrant(helper, player);
    helper.setBlock(HYDRANT_POS, Blocks.AIR);
    fireHose.inventoryTick(
        player.getMainHandItem(), helper.getLevel(), player, EquipmentSlot.MAINHAND);
    helper.assertTrue(
        FireHoseItem.getConnection(player.getMainHandItem()).isEmpty(),
        "Fire hose is still connected to a removed fire hydrant");
  }

  public static void testDisconnectsForOtherPlayer(
      GameTestHelper helper, Block fireHydrant, Item fireHose) {
    helper.setBlock(HYDRANT_POS, fireHydrant);
    Player player = playerHolding(helper, fireHose);
    ItemStack itemStack = player.getMainHandItem();
    useHydrant(helper, player);
    Player otherPlayer = playerHolding(helper, fireHose);
    otherPlayer.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
    fireHose.inventoryTick(itemStack, helper.getLevel(), otherPlayer, EquipmentSlot.MAINHAND);
    helper.assertTrue(
        FireHoseItem.getConnection(itemStack).isEmpty(),
        "Fire hose stayed connected in the hands of another player");
  }

  public static void testHydrantHealsItself(GameTestHelper helper, Block fireHydrant) {
    helper.setBlock(
        HYDRANT_POS, fireHydrant.defaultBlockState().setValue(FireHydrantBlock.HOSE, true));
    helper.succeedWhen(
        () -> helper.assertBlockProperty(HYDRANT_POS, FireHydrantBlock.HOSE, false));
  }

  public static void testUseRequiresConnection(GameTestHelper helper, Item fireHose) {
    Player player = playerHolding(helper, fireHose);
    InteractionResult result =
        fireHose.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    helper.assertFalse(
        result.consumesAction() || player.isUsingItem(),
        "Fire hose sprays without a fire hydrant");

    connectForSpraying(helper, player, FireHoseMode.JET);
    fireHose.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    helper.assertTrue(player.isUsingItem(), "Connected fire hose does not spray");
  }

  public static void testSneakingSwitchesMode(GameTestHelper helper, Item fireHose) {
    Player player = playerHolding(helper, fireHose);
    connectForSpraying(helper, player, FireHoseMode.JET);
    player.setShiftKeyDown(true);
    fireHose.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    assertMode(helper, player, FireHoseMode.SPRAY);
    fireHose.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    assertMode(helper, player, FireHoseMode.JET);
    helper.assertTrue(
        FireHoseItem.getConnection(player.getMainHandItem()).isPresent(),
        "Switching the mode disconnected the fire hose");
  }

  public static void testExtinguishesOnlyWithinRange(
      GameTestHelper helper, Item fireHose, FireHoseMode mode) {
    int range =
        mode == FireHoseMode.JET
            ? FireExtinguisherConfig.fireHoseJetRange
            : FireExtinguisherConfig.fireHoseSprayRange;
    helper.setBlock(TARGET_POS.below(), Blocks.NETHERRACK);
    helper.setBlock(TARGET_POS, Blocks.FIRE);
    Player player = playerHolding(helper, fireHose);
    connectForSpraying(helper, player, mode);

    aimDownFrom(helper, player, range + 2.5);
    sprayOnce(helper, player);
    helper.assertBlockPresent(Blocks.FIRE, TARGET_POS);

    aimDownFrom(helper, player, range - 0.5);
    sprayOnce(helper, player);
    helper.assertBlockNotPresent(Blocks.FIRE, TARGET_POS);
  }

  public static void testSpraySoaksGround(GameTestHelper helper, Item fireHose) {
    helper.setBlock(TARGET_POS.below(), Blocks.STONE);
    helper.setBlock(TARGET_POS, Blocks.STONE);
    helper.setBlock(CORNER_POS, Blocks.FARMLAND);
    helper.setBlock(OPPOSITE_CORNER_POS.below(), Blocks.STONE);
    helper.setBlock(OPPOSITE_CORNER_POS, Blocks.CONCRETE_POWDER.red());
    Player player = playerHolding(helper, fireHose);
    aimDownFrom(helper, player, 2.5);

    connectForSpraying(helper, player, FireHoseMode.JET);
    sprayOnce(helper, player);
    helper.assertBlockProperty(CORNER_POS, FarmlandBlock.MOISTURE, 0);
    helper.assertBlockPresent(Blocks.CONCRETE_POWDER.red(), OPPOSITE_CORNER_POS);

    connectForSpraying(helper, player, FireHoseMode.SPRAY);
    sprayOnce(helper, player);
    helper.assertBlockProperty(CORNER_POS, FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE);
    helper.assertBlockPresent(Blocks.CONCRETE.red(), OPPOSITE_CORNER_POS);
    assertNoFluid(helper);
  }

  public static void testSprayGrowsCropsByChance(GameTestHelper helper, Item fireHose) {
    int growthChance = FireExtinguisherConfig.fireHoseGrowthChance;
    try {
      helper.setBlock(TARGET_POS.below(), Blocks.FARMLAND);
      helper.setBlock(TARGET_POS, Blocks.WHEAT);
      Player player = playerHolding(helper, fireHose);
      connectForSpraying(helper, player, FireHoseMode.SPRAY);
      aimDownFrom(helper, player, 2.5);

      FireExtinguisherConfig.fireHoseGrowthChance = 0;
      sprayRepeatedly(helper, player, GROWTH_PULSES);
      helper.assertBlockProperty(TARGET_POS, CropBlock.AGE, 0);

      FireExtinguisherConfig.fireHoseGrowthChance = 100;
      sprayRepeatedly(helper, player, GROWTH_PULSES);
      helper.assertTrue(
          helper.getBlockState(TARGET_POS).getValue(CropBlock.AGE) > 0, "Wheat did not grow");
    } finally {
      FireExtinguisherConfig.fireHoseGrowthChance = growthChance;
    }
  }

  public static void testJetFillsCauldron(GameTestHelper helper, Item fireHose) {
    helper.setBlock(TARGET_POS, Blocks.CAULDRON);
    Player player = playerHolding(helper, fireHose);
    connectForSpraying(helper, player, FireHoseMode.JET);
    aimDownFrom(helper, player, 2.5);
    sprayOnce(helper, player);
    helper.assertBlockProperty(TARGET_POS, LayeredCauldronBlock.LEVEL, 1);
    sprayRepeatedly(helper, player, 4);
    helper.assertBlockProperty(
        TARGET_POS, LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL);
  }

  public static void testJetPushesAndPutsOutMob(GameTestHelper helper, Item fireHose) {
    Pig pig = helper.spawn(EntityTypes.PIG, OPPOSITE_CORNER_POS);
    pig.setRemainingFireTicks(BURNING_TICKS);
    float fullHealth = pig.getHealth();
    sprayJetAt(helper, fireHose, pig);
    helper.assertFalse(pig.isOnFire(), "Pig is still burning");
    helper.assertTrue(pig.getDeltaMovement().x > 0, "Pig was not pushed away");
    helper.assertTrue(pig.getHealth() == fullHealth, "Pig took damage from water");
  }

  public static void testJetPushesPlayerSteadily(GameTestHelper helper, Item fireHose) {
    int knockback = FireExtinguisherConfig.fireHoseJetKnockback;
    Player target = playerHolding(helper, fireHose);
    target.setPos(Vec3.atBottomCenterOf(helper.absolutePos(OPPOSITE_CORNER_POS)));
    helper.getLevel().addFreshEntity(target);
    try {
      FireExtinguisherConfig.fireHoseJetKnockback = 0;
      sprayJetAt(helper, fireHose, target);
      helper.assertTrue(
          target.getDeltaMovement().horizontalDistance() == 0, "Player was pushed without knockback");

      FireExtinguisherConfig.fireHoseJetKnockback = 5;
      for (int i = 0; i < 3; i++) {
        sprayJetAt(helper, fireHose, target);
      }
      helper.assertTrue(
          Math.abs(target.getDeltaMovement().horizontalDistance() - 0.5) < 0.01,
          "Player was not pushed at a steady speed");
      helper.assertTrue(target.getDeltaMovement().y <= 0, "Player was lifted by the jet");
    } finally {
      FireExtinguisherConfig.fireHoseJetKnockback = knockback;
      target.discard();
    }
  }

  public static void testJetHurtsBlaze(GameTestHelper helper, Item fireHose) {
    Blaze blaze = helper.spawn(EntityTypes.BLAZE, OPPOSITE_CORNER_POS);
    float fullHealth = blaze.getHealth();
    sprayJetAt(helper, fireHose, blaze);
    helper.assertTrue(blaze.getHealth() < fullHealth, "Blaze took no damage from water");
    blaze.discard();
  }

  private static void sprayJetAt(GameTestHelper helper, Item fireHose, LivingEntity target) {
    Player player = playerHolding(helper, fireHose);
    connectForSpraying(helper, player, FireHoseMode.JET);
    player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(CORNER_POS)));
    player.lookAt(EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter());
    sprayOnce(helper, player);
  }

  private static Player playerHolding(GameTestHelper helper, Item fireHose) {
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(CORNER_POS)));
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(fireHose));
    return player;
  }

  private static void connectForSpraying(GameTestHelper helper, Player player, FireHoseMode mode) {
    FireHoseItem.setMode(player.getMainHandItem(), mode);
    FireHoseItem.setConnection(
        player.getMainHandItem(),
        new FireHoseConnection(
            helper.absolutePos(HYDRANT_POS), helper.getLevel().dimension(), player.getUUID()));
  }

  private static void aimDownFrom(
      GameTestHelper helper, Player player, double eyeHeightAboveTarget) {
    Vec3 targetTop = Vec3.atBottomCenterOf(helper.absolutePos(TARGET_POS.above()));
    player.setPos(targetTop.add(0, eyeHeightAboveTarget - player.getEyeHeight(), 0));
    player.setXRot(90.0F);
  }

  private static void sprayOnce(GameTestHelper helper, Player player) {
    sprayRepeatedly(helper, player, 1);
  }

  private static void sprayRepeatedly(GameTestHelper helper, Player player, int pulses) {
    ItemStack itemStack = player.getMainHandItem();
    for (int i = 0; i < pulses; i++) {
      itemStack.onUseTick(helper.getLevel(), player, itemStack.getUseDuration(player));
    }
  }

  private static InteractionResult useHydrant(GameTestHelper helper, Player player) {
    return helper
        .getBlockState(HYDRANT_POS)
        .useItemOn(
            player.getMainHandItem(),
            helper.getLevel(),
            player,
            InteractionHand.MAIN_HAND,
            hydrantHit(helper));
  }

  private static void removeCooldown(Player player) {
    ItemCooldowns cooldowns = player.getCooldowns();
    cooldowns.removeCooldown(cooldowns.getCooldownGroup(player.getMainHandItem()));
  }

  private static BlockHitResult hydrantHit(GameTestHelper helper) {
    BlockPos absolutePos = helper.absolutePos(HYDRANT_POS);
    return new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false);
  }

  private static void assertConnected(GameTestHelper helper, Player player, boolean connected) {
    helper.assertTrue(
        FireHoseItem.getConnection(player.getMainHandItem()).isPresent() == connected,
        "Expected fire hose connected: " + connected);
    helper.assertBlockProperty(HYDRANT_POS, FireHydrantBlock.HOSE, connected);
  }

  private static void assertMode(GameTestHelper helper, Player player, FireHoseMode mode) {
    helper.assertTrue(
        FireHoseItem.getMode(player.getMainHandItem()) == mode, "Expected fire hose mode " + mode);
  }

  private static void assertNoFluid(GameTestHelper helper) {
    BlockPos.betweenClosed(CORNER_POS.below(), OPPOSITE_CORNER_POS.above(2))
        .forEach(
            blockPos -> {
              BlockState blockState = helper.getBlockState(blockPos);
              helper.assertTrue(
                  blockState.getFluidState().isEmpty(), "Fire hose placed " + blockState);
            });
  }
}

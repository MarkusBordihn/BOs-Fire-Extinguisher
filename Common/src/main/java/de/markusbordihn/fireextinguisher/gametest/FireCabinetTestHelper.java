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

import de.markusbordihn.fireextinguisher.block.FireCabinetBlock;
import de.markusbordihn.fireextinguisher.block.FireHydrantBlock;
import de.markusbordihn.fireextinguisher.block.entity.FireCabinetBlockEntity;
import de.markusbordihn.fireextinguisher.data.FireCabinetContents;
import de.markusbordihn.fireextinguisher.data.FireHoseConnection;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FireCabinetTestHelper {

  private static final BlockPos CABINET_POS = new BlockPos(1, 1, 1);
  private static final BlockPos WALL_POS = new BlockPos(1, 1, 2);
  private static final BlockPos HYDRANT_POS = new BlockPos(0, 1, 0);
  private static final double CENTER = 0;
  private static final double COIL = 0.35;
  private static final int USED_DAMAGE_VALUE = 42;

  private FireCabinetTestHelper() {}

  public static void testStowsHoseBeforeItem(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, true);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    clickWith(helper, player, new ItemStack(fireHose));
    helper.assertTrue(player.getMainHandItem().isEmpty(), "Fire hose stayed in the hand");
    assertContents(helper, fireHose, Items.AIR);
    assertState(helper, false, true);

    clickWith(helper, player, new ItemStack(fireHose));
    assertContents(helper, fireHose, fireHose);

    InteractionResult result = clickWith(helper, player, new ItemStack(fireHose));
    helper.assertTrue(result.consumesAction(), "Full fire cabinet did not consume the click");
    helper.assertTrue(player.getMainHandItem().is(fireHose), "Full fire cabinet took a fire hose");
  }

  public static void testStowsSingleItem(GameTestHelper helper, Block fireCabinet) {
    placeCabinet(helper, fireCabinet, true);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    clickWith(helper, player, new ItemStack(Items.TORCH, 5));
    helper.assertTrue(player.getMainHandItem().getCount() == 4, "Expected a single stowed torch");
    helper.assertTrue(contents(helper).item().getCount() == 1, "Expected one torch in the cabinet");
    assertContents(helper, Items.AIR, Items.TORCH);
    assertState(helper, false, false);

    InteractionResult result = clickWith(helper, player, new ItemStack(Items.STONE, 5));
    helper.assertTrue(result.consumesAction(), "Occupied fire cabinet did not consume the click");
    helper.assertTrue(player.getMainHandItem().getCount() == 5, "Occupied fire cabinet took stone");
    assertContents(helper, Items.AIR, Items.TORCH);
  }

  public static void testTakesClickedPart(GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    fillCabinet(helper, fireHose);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    clickAt(helper, player, CENTER);
    helper.assertTrue(player.getMainHandItem().is(Items.TORCH), "Center did not give the item");
    assertContents(helper, fireHose, Items.AIR);
    assertState(helper, true, true);

    fillCabinet(helper, fireHose);
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    clickAt(helper, player, COIL);
    helper.assertTrue(player.getMainHandItem().is(fireHose), "Coil did not give the fire hose");
    assertContents(helper, Items.AIR, Items.TORCH);
    assertState(helper, true, false);
  }

  public static void testTakesOnlyStoredPartFromAnywhere(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    cabinet(helper)
        .setContents(FireCabinetContents.EMPTY.withItem(new ItemStack(Items.TORCH)));
    clickAt(helper, player, COIL);
    helper.assertTrue(player.getMainHandItem().is(Items.TORCH), "Coil did not give the only item");

    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    cabinet(helper).setContents(FireCabinetContents.EMPTY.withHose(new ItemStack(fireHose)));
    clickAt(helper, player, CENTER);
    helper.assertTrue(player.getMainHandItem().is(fireHose), "Center did not give the only hose");
    assertContents(helper, Items.AIR, Items.AIR);
  }

  public static void testSneakingTogglesDoors(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    fillCabinet(helper, fireHose);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setShiftKeyDown(true);
    clickAt(helper, player, CENTER);
    assertState(helper, true, true);
    clickAt(helper, player, CENTER);
    assertState(helper, false, true);
    assertContents(helper, fireHose, Items.TORCH);
    helper.assertTrue(player.getMainHandItem().isEmpty(), "Sneaking took something out");
  }

  public static void testEmptyHandTogglesEmptyCabinet(GameTestHelper helper, Block fireCabinet) {
    placeCabinet(helper, fireCabinet, false);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    clickAt(helper, player, CENTER);
    assertState(helper, true, false);
    clickAt(helper, player, CENTER);
    assertState(helper, false, false);
  }

  public static void testStowsFromOffhand(GameTestHelper helper, Block fireCabinet) {
    placeCabinet(helper, fireCabinet, true);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
    helper.assertTrue(
        clickAt(helper, player, CENTER) == InteractionResult.PASS,
        "Empty main hand blocked the offhand");
    click(helper, player, InteractionHand.OFF_HAND, CENTER);
    assertContents(helper, Items.AIR, Items.TORCH);
  }

  public static void testStowingDisconnectsHose(
      GameTestHelper helper, Block fireCabinet, Block fireHydrant, Item fireHose) {
    placeCabinet(helper, fireCabinet, true);
    helper.setBlock(
        HYDRANT_POS, fireHydrant.defaultBlockState().setValue(FireHydrantBlock.HOSE, true));
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    ItemStack itemStack = new ItemStack(fireHose);
    FireHoseItem.setMode(itemStack, FireHoseMode.SPRAY);
    FireHoseItem.setConnection(
        itemStack,
        new FireHoseConnection(
            helper.absolutePos(HYDRANT_POS), helper.getLevel().dimension(), player.getUUID()));
    clickWith(helper, player, itemStack);
    ItemStack stowedHose = contents(helper).hose();
    helper.assertTrue(
        FireHoseItem.getConnection(stowedHose).isEmpty(), "Stowed fire hose is still connected");
    helper.assertTrue(
        FireHoseItem.getMode(stowedHose) == FireHoseMode.SPRAY, "Stowed fire hose lost its mode");
    helper.assertBlockProperty(HYDRANT_POS, FireHydrantBlock.HOSE, false);
  }

  public static void testContentsSurviveSaving(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    ItemStack hose = new ItemStack(fireHose);
    hose.set(DataComponents.CUSTOM_NAME, Component.literal("Station 1"));
    ItemStack axe = usedAxe();
    cabinet(helper).setContents(new FireCabinetContents(hose.copy(), axe.copy()));
    RegistryAccess registries = helper.getLevel().registryAccess();
    CompoundTag savedTag = cabinet(helper).saveWithFullMetadata(registries);
    BlockEntity loadedCabinet =
        BlockEntity.loadStatic(
            helper.absolutePos(CABINET_POS),
            helper.getBlockState(CABINET_POS),
            savedTag,
            registries);
    if (!(loadedCabinet instanceof FireCabinetBlockEntity fireCabinetBlockEntity)) {
      helper.fail("Fire cabinet did not load from " + savedTag);
      return;
    }

    FireCabinetContents loadedContents = fireCabinetBlockEntity.getContents();
    helper.assertTrue(ItemStack.matches(loadedContents.hose(), hose), "Fire hose changed");
    helper.assertTrue(ItemStack.matches(loadedContents.item(), axe), "Stored item changed");
  }

  public static void testEmptiedCabinetIsSentToClients(GameTestHelper helper, Block fireCabinet) {
    placeCabinet(helper, fireCabinet, false);
    helper.assertFalse(
        cabinet(helper).getUpdateTag(helper.getLevel().registryAccess()).isEmpty(),
        "ClientboundBlockEntityDataPacket drops empty tags, clients would keep the old item");
  }

  public static void testBreakingDropsContents(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    ItemStack axe = usedAxe();
    cabinet(helper).setContents(new FireCabinetContents(new ItemStack(fireHose), axe.copy()));
    helper.getLevel().destroyBlock(helper.absolutePos(CABINET_POS), true);
    assertDropped(helper, new ItemStack(fireCabinet));
    assertDropped(helper, new ItemStack(fireHose));
    assertDropped(helper, axe);
  }

  public static void testRemovingWallDropsCabinet(
      GameTestHelper helper, Block fireCabinet, Item fireHose) {
    placeCabinet(helper, fireCabinet, false);
    fillCabinet(helper, fireHose);
    helper.setBlock(WALL_POS, Blocks.AIR);
    helper.assertBlockNotPresent(fireCabinet, CABINET_POS);
    assertDropped(helper, new ItemStack(fireCabinet));
    assertDropped(helper, new ItemStack(fireHose));
    assertDropped(helper, new ItemStack(Items.TORCH));
  }

  public static void testOnlyMountsOnWalls(GameTestHelper helper, Block fireCabinet) {
    helper.setBlock(WALL_POS, Blocks.STONE);
    helper.assertTrue(
        canPlaceOn(helper, fireCabinet, WALL_POS, Direction.NORTH), "Wall rejected the cabinet");
    helper.assertFalse(
        canPlaceOn(helper, fireCabinet, WALL_POS, Direction.UP), "Floor accepted the cabinet");
    helper.setBlock(WALL_POS, Blocks.TORCH);
    helper.assertFalse(
        canPlaceOn(helper, fireCabinet, WALL_POS, Direction.NORTH), "Torch accepted the cabinet");
  }

  private static boolean canPlaceOn(
      GameTestHelper helper, Block fireCabinet, BlockPos supportPos, Direction clickedFace) {
    BlockPos absolutePos = helper.absolutePos(supportPos);
    BlockPlaceContext context =
        new BlockPlaceContext(
            helper.makeMockPlayer(GameType.CREATIVE),
            InteractionHand.MAIN_HAND,
            new ItemStack(fireCabinet),
            new BlockHitResult(Vec3.atCenterOf(absolutePos), clickedFace, absolutePos, false));
    return fireCabinet.getStateForPlacement(context) != null;
  }

  private static ItemStack usedAxe() {
    ItemStack axe = new ItemStack(Items.IRON_AXE);
    axe.setDamageValue(USED_DAMAGE_VALUE);
    axe.set(DataComponents.CUSTOM_NAME, Component.literal("Old Axe"));
    return axe;
  }

  private static void placeCabinet(GameTestHelper helper, Block fireCabinet, boolean open) {
    helper.setBlock(WALL_POS, Blocks.STONE);
    helper.setBlock(
        CABINET_POS,
        fireCabinet
            .defaultBlockState()
            .setValue(FireCabinetBlock.FACING, Direction.NORTH)
            .setValue(FireCabinetBlock.OPEN, open));
  }

  private static void fillCabinet(GameTestHelper helper, Item fireHose) {
    cabinet(helper)
        .setContents(new FireCabinetContents(new ItemStack(fireHose), new ItemStack(Items.TORCH)));
  }

  private static FireCabinetBlockEntity cabinet(GameTestHelper helper) {
    return (FireCabinetBlockEntity) helper.getBlockEntity(CABINET_POS);
  }

  private static FireCabinetContents contents(GameTestHelper helper) {
    return cabinet(helper).getContents();
  }

  private static InteractionResult clickWith(
      GameTestHelper helper, Player player, ItemStack itemStack) {
    player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
    return clickAt(helper, player, CENTER);
  }

  private static InteractionResult clickAt(
      GameTestHelper helper, Player player, double offsetFromCenter) {
    return click(helper, player, InteractionHand.MAIN_HAND, offsetFromCenter);
  }

  private static InteractionResult click(
      GameTestHelper helper, Player player, InteractionHand hand, double offsetFromCenter) {
    BlockPos absolutePos = helper.absolutePos(CABINET_POS);
    Vec3 clickLocation =
        Vec3.atLowerCornerOf(absolutePos).add(0.5 + offsetFromCenter, 0.5, 9 / 16D);
    return helper
        .getBlockState(CABINET_POS)
        .useItemOn(
            player.getItemInHand(hand),
            helper.getLevel(),
            player,
            hand,
            new BlockHitResult(clickLocation, Direction.NORTH, absolutePos, false))
        .result();
  }

  private static void assertContents(GameTestHelper helper, Item hose, Item item) {
    FireCabinetContents contents = contents(helper);
    helper.assertTrue(
        contents.hose().is(hose) && contents.item().is(item),
        "Expected " + hose + " and " + item + " but found " + contents);
  }

  private static void assertState(GameTestHelper helper, boolean open, boolean hasHose) {
    helper.assertBlockProperty(CABINET_POS, FireCabinetBlock.OPEN, open);
    helper.assertBlockProperty(CABINET_POS, FireCabinetBlock.HOSE, hasHose);
  }

  private static void assertDropped(GameTestHelper helper, ItemStack itemStack) {
    AABB dropArea = new AABB(helper.absolutePos(CABINET_POS)).inflate(1.5);
    helper.assertTrue(
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, dropArea).stream()
            .anyMatch(itemEntity -> ItemStack.matches(itemEntity.getItem(), itemStack)),
        "Fire cabinet did not drop " + itemStack);
  }
}

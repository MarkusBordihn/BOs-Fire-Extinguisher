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

package de.markusbordihn.fireextinguisher.item;

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.FireCabinetBlock;
import de.markusbordihn.fireextinguisher.block.FireHydrantBlock;
import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import de.markusbordihn.fireextinguisher.data.FireHoseConnection;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.hose.FireHoseConnections;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.utils.ToolTips;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FireHoseItem extends Item {

  public static final String ID = "fire_hose";
  private static final String CONNECTION_TAG = "FireHoseConnection";
  private static final String MODE_TAG = "FireHoseMode";
  private static final int USE_DURATION_TICKS = 72000;
  private static final int MODE_SWITCH_COOLDOWN_TICKS = 8;

  public FireHoseItem() {
    this(
        new Properties()
            .setId(
                ResourceKey.create(
                    Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, ID)))
            .stacksTo(1));
  }

  public FireHoseItem(Properties properties) {
    super(properties);
  }

  public static Optional<FireHoseConnection> getConnection(ItemStack itemStack) {
    if (!(itemStack.getItem() instanceof FireHoseItem)) {
      return Optional.empty();
    }

    CompoundTag customData = getCustomData(itemStack);
    return customData.contains(CONNECTION_TAG)
        ? FireHoseConnection.fromTag(customData.get(CONNECTION_TAG))
        : Optional.empty();
  }

  public static void setConnection(ItemStack itemStack, FireHoseConnection connection) {
    connection
        .createTag()
        .ifPresent(
            connectionTag ->
                CustomData.update(
                    DataComponents.CUSTOM_DATA,
                    itemStack,
                    itemTag -> itemTag.put(CONNECTION_TAG, connectionTag)));
  }

  public static void clearConnection(ItemStack itemStack) {
    CustomData.update(
        DataComponents.CUSTOM_DATA, itemStack, itemTag -> itemTag.remove(CONNECTION_TAG));
  }

  public static FireHoseMode getMode(ItemStack itemStack) {
    return FireHoseMode.CODEC.byName(
        getCustomData(itemStack).getStringOr(MODE_TAG, ""), FireHoseMode.JET);
  }

  public static void setMode(ItemStack itemStack, FireHoseMode mode) {
    CustomData.update(
        DataComponents.CUSTOM_DATA,
        itemStack,
        itemTag -> itemTag.putString(MODE_TAG, mode.getSerializedName()));
  }

  private static CompoundTag getCustomData(ItemStack itemStack) {
    return itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    BlockPos blockPos = context.getClickedPos();
    BlockState blockState = level.getBlockState(blockPos);
    Player player = context.getPlayer();
    if (player == null
        || !(blockState.getBlock() instanceof FireHydrantBlock
            || blockState.getBlock() instanceof FireCabinetBlock)) {
      return InteractionResult.PASS;
    }

    return blockState.useItemOn(
        context.getItemInHand(),
        level,
        player,
        context.getHand(),
        new BlockHitResult(
            context.getClickLocation(), context.getClickedFace(), blockPos, context.isInside()));
  }

  @Override
  public InteractionResult use(Level level, Player player, InteractionHand hand) {
    ItemStack itemStack = player.getItemInHand(hand);
    if (player.isSecondaryUseActive()) {
      if (level instanceof ServerLevel serverLevel) {
        this.switchMode(serverLevel, player, itemStack);
      }
      return InteractionResult.SUCCESS;
    }

    if (getConnection(itemStack).isEmpty()) {
      if (!level.isClientSide()) {
        player.displayClientMessage(
            Component.translatable(Constants.TEXT_PREFIX + ID + "_not_connected"), true);
      }
      return InteractionResult.PASS;
    }

    player.startUsingItem(hand);
    return InteractionResult.CONSUME;
  }

  private void switchMode(ServerLevel serverLevel, Player player, ItemStack itemStack) {
    FireHoseMode mode = getMode(itemStack).next();
    setMode(itemStack, mode);
    player.getCooldowns().addCooldown(itemStack, MODE_SWITCH_COOLDOWN_TICKS);
    serverLevel.playSound(
        null,
        player.blockPosition(),
        SoundEvents.LEVER_CLICK,
        SoundSource.PLAYERS,
        0.5F,
        mode == FireHoseMode.JET ? 1.3F : 0.8F);
    player.displayClientMessage(
        Component.translatable(
            Constants.TEXT_PREFIX + ID + "_mode_" + mode.getSerializedName()),
        true);
  }

  @Override
  public void onUseTick(
      Level level, LivingEntity livingEntity, ItemStack itemStack, int remainingUseTicks) {
    if (getConnection(itemStack).isEmpty()) {
      livingEntity.stopUsingItem();
      return;
    }

    if (!(livingEntity instanceof Player player)) {
      return;
    }

    if (level.isClientSide()) {
      FireHoseSpray.showWater(level, player, itemStack);
    }
    int usedTicks = this.getUseDuration(itemStack, livingEntity) - remainingUseTicks;
    if (level instanceof ServerLevel serverLevel
        && usedTicks % FireHoseSpray.PULSE_INTERVAL_TICKS == 0) {
      FireHoseSpray.pulse(
          serverLevel, player, itemStack, usedTicks / FireHoseSpray.PULSE_INTERVAL_TICKS);
    }
  }

  @Override
  public void inventoryTick(
      ItemStack itemStack, ServerLevel serverLevel, Entity entity, EquipmentSlot equipmentSlot) {
    if (entity instanceof Player player) {
      FireHoseConnections.checkConnection(serverLevel, player, itemStack);
    }
  }

  @Override
  public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
    return USE_DURATION_TICKS;
  }

  @Override
  public void appendHoverText(
      ItemStack itemStack,
      TooltipContext tooltipContext,
      TooltipDisplay tooltipDisplay,
      Consumer<Component> tooltipConsumer,
      TooltipFlag tooltipFlag) {
    ToolTips.addTooltip(
        tooltipConsumer,
        Component.translatable(
                Constants.TOOLTIP_PREFIX + ID, FireExtinguisherConfig.fireHoseJetRange)
            .withStyle(ChatFormatting.GRAY));
    ToolTips.addTooltip(
        tooltipConsumer,
        Component.translatable(Constants.TEXT_PREFIX + ID + "_use")
            .withStyle(ChatFormatting.GREEN));
    ToolTips.addTooltip(
        tooltipConsumer,
        Component.translatable(Constants.TEXT_PREFIX + ID + "_mode")
            .withStyle(ChatFormatting.DARK_GREEN));
  }
}

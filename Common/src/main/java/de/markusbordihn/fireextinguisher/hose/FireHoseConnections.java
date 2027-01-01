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

package de.markusbordihn.fireextinguisher.hose;

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.FireHydrantBlock;
import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import de.markusbordihn.fireextinguisher.data.FireHoseConnection;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FireHoseConnections {

  private static final int CONNECT_COOLDOWN_TICKS = 10;
  private static final double HOLDER_SEARCH_MARGIN = 4.0;
  private static final Set<UUID> PLAYERS_WITH_TAUT_HOSE = new HashSet<>();

  private FireHoseConnections() {}

  public static void toggle(
      ServerLevel serverLevel, BlockPos hydrantPos, Player player, ItemStack itemStack) {
    if (player.getCooldowns().isOnCooldown(itemStack)) {
      return;
    }

    player.getCooldowns().addCooldown(itemStack, CONNECT_COOLDOWN_TICKS);
    if (isConnectedTo(serverLevel, hydrantPos, player, itemStack)) {
      disconnect(serverLevel, itemStack);
      SoundEvents.CHAIN
          .breakSound()
          .ifPresent(
              chainBreakSound ->
                  serverLevel.playSound(
                      null, hydrantPos, chainBreakSound.value(), SoundSource.BLOCKS, 1.0F, 1.0F));
      return;
    }

    releaseIfUnused(serverLevel, hydrantPos);
    if (hasHose(serverLevel.getBlockState(hydrantPos))) {
      player.sendOverlayMessage(
          Component.translatable(Constants.TEXT_PREFIX + FireHydrantBlock.ID + "_in_use"));
      return;
    }

    disconnect(serverLevel, itemStack);
    FireHoseItem.setConnection(
        itemStack,
        new FireHoseConnection(hydrantPos.immutable(), serverLevel.dimension(), player.getUUID()));
    setHose(serverLevel, hydrantPos, true);
    SoundEvents.CHAIN
        .placeSound()
        .ifPresent(
            chainPlaceSound ->
                serverLevel.playSound(
                    null, hydrantPos, chainPlaceSound.value(), SoundSource.BLOCKS, 1.0F, 1.0F));
    serverLevel.playSound(
        null, hydrantPos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
  }

  public static void disconnect(ServerLevel serverLevel, ItemStack itemStack) {
    Optional<FireHoseConnection> connection = FireHoseItem.getConnection(itemStack);
    FireHoseItem.clearConnection(itemStack);
    if (connection.isEmpty()) {
      return;
    }

    PLAYERS_WITH_TAUT_HOSE.remove(connection.get().playerId());
    ServerLevel hydrantLevel =
        serverLevel.getServer().getLevel(connection.get().dimension());
    if (hydrantLevel != null) {
      releaseIfUnused(hydrantLevel, connection.get().hydrantPos());
    }
  }

  public static void checkConnection(
      ServerLevel serverLevel, Player player, ItemStack itemStack) {
    Optional<FireHoseConnection> connection = FireHoseItem.getConnection(itemStack);
    if (connection.isEmpty()) {
      return;
    }

    BlockPos hydrantPos = connection.get().hydrantPos();
    if (!isInHand(player, itemStack)
        || !isConnectedTo(serverLevel, hydrantPos, player, itemStack)
        || !serverLevel.isLoaded(hydrantPos)
        || !hasHose(serverLevel.getBlockState(hydrantPos))) {
      disconnect(serverLevel, itemStack);
      return;
    }

    Vec3 couplingPosition =
        FireHydrantBlock.getCouplingPosition(serverLevel.getBlockState(hydrantPos), hydrantPos);
    double hoseLength = couplingPosition.distanceTo(player.getBoundingBox().getCenter());
    if (hoseLength > FireExtinguisherConfig.fireHoseLength) {
      disconnect(serverLevel, itemStack);
      announceDetached(serverLevel, couplingPosition, player);
    } else if (hoseLength <= FireExtinguisherConfig.fireHoseLength - 1.0) {
      PLAYERS_WITH_TAUT_HOSE.remove(player.getUUID());
    } else if (PLAYERS_WITH_TAUT_HOSE.add(player.getUUID())) {
      announceTaut(serverLevel, player);
    }
  }

  public static void releaseIfUnused(ServerLevel serverLevel, BlockPos hydrantPos) {
    if (!serverLevel.isLoaded(hydrantPos)
        || !hasHose(serverLevel.getBlockState(hydrantPos))
        || !findHolders(serverLevel, hydrantPos).isEmpty()) {
      return;
    }

    setHose(serverLevel, hydrantPos, false);
  }

  public static void keepSingleHolder(ServerLevel serverLevel, BlockPos hydrantPos) {
    findHolders(serverLevel, hydrantPos).stream()
        .skip(1)
        .flatMap(
            player ->
                Stream.of(player.getMainHandItem(), player.getOffhandItem())
                    .filter(
                        itemStack -> isConnectedTo(serverLevel, hydrantPos, player, itemStack)))
        .forEach(itemStack -> disconnect(serverLevel, itemStack));
  }

  public static boolean hasHose(BlockState blockState) {
    return blockState.getBlock() instanceof FireHydrantBlock
        && blockState.getValue(FireHydrantBlock.HOSE);
  }

  public static boolean isConnectedTo(
      Level level, BlockPos hydrantPos, Player player, ItemStack itemStack) {
    return FireHoseItem.getConnection(itemStack)
        .filter(connection -> connection.hydrantPos().equals(hydrantPos))
        .filter(connection -> connection.dimension() == level.dimension())
        .filter(connection -> connection.playerId().equals(player.getUUID()))
        .isPresent();
  }

  private static void setHose(ServerLevel serverLevel, BlockPos hydrantPos, boolean hasHose) {
    BlockState blockState = serverLevel.getBlockState(hydrantPos);
    if (blockState.getBlock() instanceof FireHydrantBlock) {
      serverLevel.setBlock(hydrantPos, blockState.setValue(FireHydrantBlock.HOSE, hasHose), 3);
    }
  }

  private static List<Player> findHolders(ServerLevel serverLevel, BlockPos hydrantPos) {
    AABB searchArea =
        new AABB(hydrantPos).inflate(FireExtinguisherConfig.fireHoseLength + HOLDER_SEARCH_MARGIN);
    return serverLevel.getEntitiesOfClass(
        Player.class,
        searchArea,
        player ->
            player.isAlive()
                && (isConnectedTo(serverLevel, hydrantPos, player, player.getMainHandItem())
                    || isConnectedTo(serverLevel, hydrantPos, player, player.getOffhandItem())));
  }

  private static boolean isInHand(Player player, ItemStack itemStack) {
    return player.getMainHandItem() == itemStack || player.getOffhandItem() == itemStack;
  }

  private static void announceTaut(ServerLevel serverLevel, Player player) {
    serverLevel.playSound(
        null,
        player.blockPosition(),
        SoundEvents.LEAD_TIED,
        SoundSource.PLAYERS,
        1.0F,
        1.0F);
    player.sendOverlayMessage(
        Component.translatable(Constants.TEXT_PREFIX + FireHoseItem.ID + "_taut"));
  }

  private static void announceDetached(
      ServerLevel serverLevel, Vec3 couplingPosition, Player player) {
    serverLevel.playSound(
        null,
        player.blockPosition(),
        SoundEvents.LEAD_UNTIED,
        SoundSource.PLAYERS,
        1.0F,
        1.0F);
    serverLevel.sendParticles(
        ParticleTypes.SPLASH,
        couplingPosition.x,
        couplingPosition.y,
        couplingPosition.z,
        12,
        0.2,
        0.2,
        0.2,
        0.1);
    player.sendOverlayMessage(
        Component.translatable(Constants.TEXT_PREFIX + FireHoseItem.ID + "_detached"));
  }
}

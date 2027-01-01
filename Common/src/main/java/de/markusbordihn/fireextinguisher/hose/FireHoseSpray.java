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

import de.markusbordihn.fireextinguisher.config.FireExtinguisherConfig;
import de.markusbordihn.fireextinguisher.data.FireHoseMode;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import de.markusbordihn.fireextinguisher.utils.FireDetection;
import de.markusbordihn.fireextinguisher.utils.Watering;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class FireHoseSpray {

  public static final int PULSE_INTERVAL_TICKS = 4;
  private static final int JET_RADIUS = 1;
  private static final int SPRAY_RADIUS = 2;
  private static final int SPRAY_RADIUS_Y = 1;
  private static final double JET_SPEED_PER_KNOCKBACK = 0.1;
  private static final float JET_DAMAGE = 1.0F;
  private static final int JET_SOUND_PULSES = 2;
  private static final int SPRAY_SOUND_PULSES = 3;
  private static final double JET_PARTICLES_PER_BLOCK = 2.5;
  private static final int JET_IMPACT_PARTICLES = 4;
  private static final int SPRAY_PARTICLES = 16;
  private static final int SPRAY_IMPACT_PARTICLES = 3;
  private static final Vector3f BRIGHT_WATER_COLOR = new Vector3f(0.65F, 0.85F, 1.0F);
  private static final DustParticleOptions BRIGHT_WATER =
      new DustParticleOptions(BRIGHT_WATER_COLOR, 1.0F);
  private static final DustParticleOptions FIRST_PERSON_BRIGHT_WATER =
      new DustParticleOptions(BRIGHT_WATER_COLOR, 0.5F);
  private static final int FIRST_PERSON_BRIGHT_WATER_INTERVAL = 2;
  private static final double JET_SPREAD = 0.03;
  private static final double JET_IMPACT_SPREAD = 0.25;
  private static final double JET_DROP_SPEED = 0.1;
  private static final double SPRAY_SPREAD_AT_NOZZLE = 0.05;
  private static final double SPRAY_SPREAD_AT_TARGET = 1.25;
  private static final double NOZZLE_FORWARD_OFFSET = 0.9;
  private static final double NOZZLE_SIDE_OFFSET = 0.18;
  private static final double NOZZLE_DOWN_OFFSET = 0.21;

  private static Predicate<Player> isSeenInFirstPerson = player -> false;
  private static Function<Player, Vec3> thirdPersonNozzleTip = Player::getEyePosition;

  private FireHoseSpray() {}

  public static void setNozzleView(
      Predicate<Player> firstPersonCheck, Function<Player, Vec3> nozzleTip) {
    isSeenInFirstPerson = firstPersonCheck;
    thirdPersonNozzleTip = nozzleTip;
  }

  public static void pulse(
      ServerLevel serverLevel, Player player, ItemStack itemStack, int pulseCount) {
    if (FireHoseItem.getMode(itemStack) == FireHoseMode.JET) {
      pulseJet(serverLevel, player, itemStack, pulseCount);
    } else {
      pulseSpray(serverLevel, player, itemStack, pulseCount);
    }
  }

  private static void pulseJet(
      ServerLevel serverLevel, Player player, ItemStack itemStack, int pulseCount) {
    if (pulseCount % JET_SOUND_PULSES == 0) {
      playSound(serverLevel, player.blockPosition(), SoundEvents.GENERIC_SPLASH, 0.5F, 1.6F);
    }

    Predicate<BlockPos> mayChange = mayChange(serverLevel, player, itemStack);
    BlockHitResult blockHit =
        aimAtFireOrBlock(serverLevel, player, FireExtinguisherConfig.fireHoseJetRange);
    LivingEntity target = findTarget(serverLevel, player, blockHit.getLocation());
    if (target != null) {
      hitWithJet(serverLevel, player, target);
      extinguish(serverLevel, target.blockPosition(), JET_RADIUS, JET_RADIUS, mayChange);
      return;
    }

    if (blockHit.getType() == HitResult.Type.BLOCK) {
      extinguish(serverLevel, getWetPos(blockHit), JET_RADIUS, JET_RADIUS, mayChange);
      if (mayChange.test(blockHit.getBlockPos())) {
        fillCauldron(serverLevel, blockHit.getBlockPos());
      }
    }
  }

  private static void pulseSpray(
      ServerLevel serverLevel, Player player, ItemStack itemStack, int pulseCount) {
    if (pulseCount % SPRAY_SOUND_PULSES == 0) {
      playSound(serverLevel, player.blockPosition(), SoundEvents.WEATHER_RAIN, 0.5F, 1.4F);
    }

    BlockPos center = getSprayCenter(serverLevel, player);
    Predicate<BlockPos> mayChange = mayChange(serverLevel, player, itemStack);
    extinguish(serverLevel, center, SPRAY_RADIUS, SPRAY_RADIUS_Y, mayChange);
    Watering.waterPlantsWithin(
        serverLevel, center, SPRAY_RADIUS, SPRAY_RADIUS_Y, SPRAY_RADIUS, mayChange);
    Watering.hardenConcretePowderWithin(
        serverLevel, center, SPRAY_RADIUS, SPRAY_RADIUS_Y, SPRAY_RADIUS, mayChange);
    AABB wetArea = new AABB(center).inflate(SPRAY_RADIUS, SPRAY_RADIUS_Y, SPRAY_RADIUS);
    serverLevel
        .getEntitiesOfClass(Entity.class, wetArea, Entity::isOnFire)
        .forEach(Entity::clearFire);
  }

  private static BlockPos getSprayCenter(Level level, Player player) {
    int range = FireExtinguisherConfig.fireHoseSprayRange;
    BlockHitResult blockHit = aimAtFireOrBlock(level, player, range);
    if (blockHit.getType() == HitResult.Type.MISS) {
      return BlockPos.containing(
          player.getEyePosition().add(player.getLookAngle().scale(Math.max(1, range - 1))));
    }
    return getWetPos(blockHit);
  }

  private static Predicate<BlockPos> mayChange(
      ServerLevel serverLevel, Player player, ItemStack itemStack) {
    Vec3 lookAngle = player.getLookAngle();
    Direction facedSide =
        Direction.getNearest(lookAngle.x, lookAngle.y, lookAngle.z).getOpposite();
    return blockPos ->
        serverLevel.mayInteract(player, blockPos)
            && player.mayUseItemAt(blockPos, facedSide, itemStack);
  }

  private static BlockHitResult aimAtFireOrBlock(Level level, Player player, double range) {
    Vec3 eyePosition = player.getEyePosition();
    Vec3 lookAngle = player.getLookAngle();
    Vec3 endPosition = eyePosition.add(lookAngle.scale(range));
    Direction facedSide =
        Direction.getNearest(lookAngle.x, lookAngle.y, lookAngle.z).getOpposite();
    return BlockGetter.traverseBlocks(
        eyePosition,
        endPosition,
        level,
        (traversedLevel, blockPos) -> {
          BlockState blockState = traversedLevel.getBlockState(blockPos);
          if (FireDetection.isFireBlock(blockState)) {
            return new BlockHitResult(
                Vec3.atCenterOf(blockPos), facedSide, blockPos.immutable(), true);
          }

          return traversedLevel.clipWithInteractionOverride(
              eyePosition,
              endPosition,
              blockPos,
              blockState.getCollisionShape(traversedLevel, blockPos),
              blockState);
        },
        traversedLevel ->
            BlockHitResult.miss(endPosition, facedSide, BlockPos.containing(endPosition)));
  }

  private static BlockPos getWetPos(BlockHitResult blockHit) {
    return blockHit.isInside()
        ? blockHit.getBlockPos()
        : blockHit.getBlockPos().relative(blockHit.getDirection());
  }

  private static LivingEntity findTarget(Level level, Player player, Vec3 endPosition) {
    Vec3 eyePosition = player.getEyePosition();
    AABB searchArea =
        player
            .getBoundingBox()
            .expandTowards(endPosition.subtract(eyePosition))
            .inflate(1.0);
    EntityHitResult entityHit =
        ProjectileUtil.getEntityHitResult(
            level,
            player,
            eyePosition,
            endPosition,
            searchArea,
            entity ->
                entity instanceof LivingEntity
                    && !entity.isSpectator()
                    && entity.isPickable()
                    && !entity.isPassengerOfSameVehicle(player));
    if (entityHit != null && entityHit.getEntity() instanceof LivingEntity livingEntity) {
      return livingEntity;
    }
    return null;
  }

  private static void hitWithJet(ServerLevel serverLevel, Player player, LivingEntity target) {
    target.clearFire();
    if (target instanceof Player otherPlayer && !player.canHarmPlayer(otherPlayer)) {
      return;
    }

    pushAway(player, target);
    if (target.isSensitiveToWater() || target instanceof Blaze) {
      target.hurt(serverLevel.damageSources().indirectMagic(player, player), JET_DAMAGE);
    }
  }

  private static void pushAway(Player player, LivingEntity target) {
    double fullSpeed = FireExtinguisherConfig.fireHoseJetKnockback * JET_SPEED_PER_KNOCKBACK;
    double pushSpeed = fullSpeed * (1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    if (pushSpeed <= 0) {
      return;
    }

    Vec3 pushDirection = player.getLookAngle().multiply(1, 0, 1).normalize();
    Vec3 movement = target.getKnownMovement();
    double missingSpeed = pushSpeed - movement.dot(pushDirection);
    if (missingSpeed > 0) {
      target.setDeltaMovement(movement.add(pushDirection.scale(missingSpeed)));
      target.hurtMarked = true;
    }
  }

  private static void extinguish(
      ServerLevel serverLevel,
      BlockPos center,
      int radius,
      int radiusY,
      Predicate<BlockPos> mayChange) {
    int extinguished =
        FireDetection.extinguishWithin(serverLevel, center, radius, radiusY, radius, mayChange);
    if (extinguished > 0) {
      playSound(serverLevel, center, SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F);
    }
  }

  private static void fillCauldron(ServerLevel serverLevel, BlockPos blockPos) {
    BlockState blockState = serverLevel.getBlockState(blockPos);
    if (blockState.is(Blocks.CAULDRON)) {
      serverLevel.setBlockAndUpdate(blockPos, Blocks.WATER_CAULDRON.defaultBlockState());
    } else if (blockState.is(Blocks.WATER_CAULDRON)
        && blockState.getValue(LayeredCauldronBlock.LEVEL) < LayeredCauldronBlock.MAX_FILL_LEVEL) {
      serverLevel.setBlockAndUpdate(blockPos, blockState.cycle(LayeredCauldronBlock.LEVEL));
    }
  }

  public static void showWater(Level level, Player player, ItemStack itemStack) {
    if (FireHoseItem.getMode(itemStack) == FireHoseMode.JET) {
      showJet(level, player);
    } else {
      showSpray(level, player);
    }
  }

  private static void showJet(Level level, Player player) {
    Vec3 impactPosition =
        aimAtFireOrBlock(level, player, FireExtinguisherConfig.fireHoseJetRange).getLocation();
    LivingEntity target = findTarget(level, player, impactPosition);
    if (target != null) {
      AABB targetBox = target.getBoundingBox();
      impactPosition =
          targetBox.clip(player.getEyePosition(), impactPosition).orElse(targetBox.getCenter());
    }

    Vec3 nozzlePosition = getNozzlePosition(player, impactPosition);
    Vec3 path = impactPosition.subtract(nozzlePosition);
    Vec3 dropSpeed = path.normalize().scale(JET_DROP_SPEED);
    boolean isFirstPerson = isSeenInFirstPerson.test(player);
    ParticleOptions brightWater = isFirstPerson ? FIRST_PERSON_BRIGHT_WATER : BRIGHT_WATER;
    int brightWaterInterval = isFirstPerson ? FIRST_PERSON_BRIGHT_WATER_INTERVAL : 1;
    int particles = Math.max(1, (int) Math.ceil(path.length() * JET_PARTICLES_PER_BLOCK));
    for (int i = 0; i < particles; i++) {
      double progress = (i + level.getRandom().nextDouble()) / particles;
      Vec3 dropPosition = nozzlePosition.add(path.scale(progress));
      addParticle(level, ParticleTypes.FISHING, dropPosition, JET_SPREAD, dropSpeed);
      if (i % brightWaterInterval == 0) {
        addParticle(level, brightWater, dropPosition, JET_SPREAD, dropSpeed);
      }
    }
    for (int i = 0; i < JET_IMPACT_PARTICLES; i++) {
      addParticle(level, ParticleTypes.SPLASH, impactPosition, JET_IMPACT_SPREAD, Vec3.ZERO);
      if (i % brightWaterInterval == 0) {
        addParticle(level, brightWater, impactPosition, JET_IMPACT_SPREAD, Vec3.ZERO);
      }
    }
  }

  private static void showSpray(Level level, Player player) {
    Vec3 targetPosition = Vec3.atCenterOf(getSprayCenter(level, player));
    Vec3 nozzlePosition = getNozzlePosition(player, targetPosition);
    boolean isSeenFromOutside = !isSeenInFirstPerson.test(player);
    for (int i = 0; i < SPRAY_PARTICLES; i++) {
      double progress = (i + level.getRandom().nextDouble()) / SPRAY_PARTICLES;
      double spread = Mth.lerp(progress, SPRAY_SPREAD_AT_NOZZLE, SPRAY_SPREAD_AT_TARGET);
      Vec3 dropPosition = nozzlePosition.lerp(targetPosition, progress);
      addParticle(level, ParticleTypes.SPLASH, dropPosition, spread, Vec3.ZERO);
      if (isSeenFromOutside) {
        addParticle(level, BRIGHT_WATER, dropPosition, spread, Vec3.ZERO);
      }
    }
    for (int i = 0; i < SPRAY_IMPACT_PARTICLES; i++) {
      addParticle(
          level, ParticleTypes.RAIN, targetPosition, SPRAY_SPREAD_AT_TARGET, Vec3.ZERO);
    }
  }

  private static Vec3 getNozzlePosition(Player player, Vec3 targetPosition) {
    if (!isSeenInFirstPerson.test(player)) {
      return thirdPersonNozzleTip.apply(player);
    }

    Vec3 eyePosition = player.getEyePosition();
    double forwardOffset =
        Math.min(NOZZLE_FORWARD_OFFSET, eyePosition.distanceTo(targetPosition) * 0.5);
    boolean isMainHand = player.getUsedItemHand() == InteractionHand.MAIN_HAND;
    boolean isRightHand = isMainHand == (player.getMainArm() == HumanoidArm.RIGHT);
    Vec3 rightward = Vec3.directionFromRotation(0, player.getYRot() + 90);
    return eyePosition
        .add(player.getLookAngle().scale(forwardOffset))
        .add(rightward.scale(isRightHand ? NOZZLE_SIDE_OFFSET : -NOZZLE_SIDE_OFFSET))
        .subtract(player.getUpVector(1).scale(NOZZLE_DOWN_OFFSET));
  }

  private static void addParticle(
      Level level, ParticleOptions particle, Vec3 center, double spread, Vec3 speed) {
    RandomSource random = level.getRandom();
    level.addParticle(
        particle,
        center.x + (random.nextDouble() * 2 - 1) * spread,
        center.y + (random.nextDouble() * 2 - 1) * spread,
        center.z + (random.nextDouble() * 2 - 1) * spread,
        speed.x,
        speed.y,
        speed.z);
  }

  private static void playSound(
      ServerLevel serverLevel,
      BlockPos blockPos,
      SoundEvent soundEvent,
      float volume,
      float pitch) {
    serverLevel.playSound(null, blockPos, soundEvent, SoundSource.PLAYERS, volume, pitch);
  }
}

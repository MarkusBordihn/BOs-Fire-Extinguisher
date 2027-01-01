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

package de.markusbordihn.fireextinguisher.block;

import com.mojang.serialization.MapCodec;
import de.markusbordihn.fireextinguisher.block.entity.FireCabinetBlockEntity;
import de.markusbordihn.fireextinguisher.data.FireCabinetContents;
import de.markusbordihn.fireextinguisher.hose.FireHoseConnections;
import de.markusbordihn.fireextinguisher.item.FireHoseItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FireCabinetBlock extends HorizontalDirectionalBlock implements EntityBlock {

  public static final MapCodec<FireCabinetBlock> CODEC = simpleCodec(FireCabinetBlock::new);
  public static final String NAME = "fire_cabinet";
  public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
  public static final BooleanProperty HOSE = BooleanProperty.create("hose");
  public static final double COIL_OPENING_HALF_WIDTH = 4 / 16D;
  protected static final VoxelShape NORTH_AABB = Block.box(1, 1, 9, 15, 15, 16);
  protected static final VoxelShape EAST_AABB = Block.box(0, 1, 1, 7, 15, 15);
  protected static final VoxelShape SOUTH_AABB = Block.box(1, 1, 0, 15, 15, 7);
  protected static final VoxelShape WEST_AABB = Block.box(9, 1, 1, 16, 15, 15);

  public FireCabinetBlock(BlockBehaviour.Properties properties) {
    super(properties);
    this.registerDefaultState(
        this.stateDefinition
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(HOSE, false));
  }

  private static boolean isInCoilOpening(
      BlockState blockState, BlockPos blockPos, BlockHitResult blockHitResult) {
    Vec3 hitOffset = blockHitResult.getLocation().subtract(Vec3.atCenterOf(blockPos));
    Vec3 sideways =
        Vec3.atLowerCornerOf(blockState.getValue(FACING).getClockWise().getNormal());
    return Math.abs(hitOffset.dot(sideways)) <= COIL_OPENING_HALF_WIDTH
        && Math.abs(hitOffset.y) <= COIL_OPENING_HALF_WIDTH;
  }

  private static void playSound(
      ServerLevel serverLevel, BlockPos blockPos, SoundEvent soundEvent) {
    serverLevel.playSound(null, blockPos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(
      StateDefinition.Builder<Block, BlockState> stateDefinition) {
    stateDefinition.add(FACING, OPEN, HOSE);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
    return new FireCabinetBlockEntity(blockPos, blockState);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    Direction clickedFace = context.getClickedFace();
    if (!clickedFace.getAxis().isHorizontal()) {
      return null;
    }

    BlockState blockState = this.defaultBlockState().setValue(FACING, clickedFace);
    return blockState.canSurvive(context.getLevel(), context.getClickedPos()) ? blockState : null;
  }

  @Override
  public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
    return FaceAttachedHorizontalDirectionalBlock.canAttach(
        levelReader, blockPos, blockState.getValue(FACING).getOpposite());
  }

  @Override
  public BlockState updateShape(
      BlockState blockState,
      Direction direction,
      BlockState neighborState,
      LevelAccessor levelAccessor,
      BlockPos blockPos,
      BlockPos neighborPos) {
    if (direction == blockState.getValue(FACING).getOpposite()
        && !blockState.canSurvive(levelAccessor, blockPos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(
        blockState, direction, neighborState, levelAccessor, blockPos, neighborPos);
  }

  @Override
  public VoxelShape getShape(
      BlockState blockState,
      BlockGetter blockGetter,
      BlockPos blockPos,
      CollisionContext collisionContext) {
    return switch (blockState.getValue(FACING)) {
      case EAST -> EAST_AABB;
      case SOUTH -> SOUTH_AABB;
      case WEST -> WEST_AABB;
      default -> NORTH_AABB;
    };
  }

  @Override
  protected boolean isPathfindable(BlockState blockState, PathComputationType pathComputationType) {
    return false;
  }

  @Override
  protected ItemInteractionResult useItemOn(
      ItemStack heldItem,
      BlockState blockState,
      Level level,
      BlockPos blockPos,
      Player player,
      InteractionHand interactionHand,
      BlockHitResult blockHitResult) {
    if (!(level.getBlockEntity(blockPos) instanceof FireCabinetBlockEntity fireCabinet)) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    FireCabinetContents contents = fireCabinet.getContents();
    boolean offhandMayStow =
        interactionHand == InteractionHand.MAIN_HAND && !player.getOffhandItem().isEmpty();
    if (heldItem.isEmpty() && contents.isEmpty() && offhandMayStow) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    if (level instanceof ServerLevel serverLevel) {
      if (!heldItem.isEmpty()) {
        this.stow(serverLevel, blockPos, blockState, player, fireCabinet, heldItem);
      } else if (player.isSecondaryUseActive() || contents.isEmpty()) {
        this.update(
            serverLevel, blockPos, blockState, player, fireCabinet, !blockState.getValue(OPEN));
      } else {
        boolean takesItem =
            contents.hose().isEmpty()
                || (!contents.item().isEmpty()
                    && isInCoilOpening(blockState, blockPos, blockHitResult));
        player.setItemInHand(interactionHand, takesItem ? contents.item() : contents.hose());
        fireCabinet.setContents(
            takesItem
                ? contents.withItem(ItemStack.EMPTY)
                : contents.withHose(ItemStack.EMPTY));
        playSound(serverLevel, blockPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM);
        this.update(serverLevel, blockPos, blockState, player, fireCabinet, true);
      }
    }
    return ItemInteractionResult.sidedSuccess(level.isClientSide);
  }

  private void stow(
      ServerLevel serverLevel,
      BlockPos blockPos,
      BlockState blockState,
      Player player,
      FireCabinetBlockEntity fireCabinet,
      ItemStack heldItem) {
    FireCabinetContents contents = fireCabinet.getContents();
    boolean isHose = heldItem.getItem() instanceof FireHoseItem;
    boolean fitsHosePlace = isHose && contents.hose().isEmpty();
    if (!fitsHosePlace && !contents.item().isEmpty()) {
      return;
    }

    if (isHose) {
      FireHoseConnections.disconnect(serverLevel, heldItem);
    }
    ItemStack stowedItem = heldItem.split(1);
    fireCabinet.setContents(
        fitsHosePlace ? contents.withHose(stowedItem) : contents.withItem(stowedItem));
    playSound(serverLevel, blockPos, SoundEvents.ITEM_FRAME_ADD_ITEM);
    this.update(serverLevel, blockPos, blockState, player, fireCabinet, false);
  }

  private void update(
      ServerLevel serverLevel,
      BlockPos blockPos,
      BlockState blockState,
      Player player,
      FireCabinetBlockEntity fireCabinet,
      boolean open) {
    BlockState updatedState =
        blockState
            .setValue(OPEN, open)
            .setValue(HOSE, !fireCabinet.getContents().hose().isEmpty());
    serverLevel.setBlock(blockPos, updatedState, 3);
    serverLevel.sendBlockUpdated(blockPos, blockState, updatedState, 3);
    if (open != blockState.getValue(OPEN)) {
      playSound(
          serverLevel,
          blockPos,
          open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE);
    }
    serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
  }

  @Override
  public void onRemove(
      BlockState blockState,
      Level level,
      BlockPos blockPos,
      BlockState newBlockState,
      boolean isMoving) {
    if (!blockState.is(newBlockState.getBlock())
        && level.getBlockEntity(blockPos) instanceof FireCabinetBlockEntity fireCabinet) {
      double x = blockPos.getX();
      double y = blockPos.getY();
      double z = blockPos.getZ();
      Containers.dropItemStack(level, x, y, z, fireCabinet.getContents().hose());
      Containers.dropItemStack(level, x, y, z, fireCabinet.getContents().item());
    }
    super.onRemove(blockState, level, blockPos, newBlockState, isMoving);
  }
}

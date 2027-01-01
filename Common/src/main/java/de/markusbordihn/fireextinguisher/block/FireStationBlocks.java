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

import de.markusbordihn.fireextinguisher.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class FireStationBlocks {

  public static final Block FIRE_POLE =
      new FirePoleBlock(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, FirePoleBlock.ID)))
              .mapColor(MapColor.COLOR_YELLOW)
              .strength(2.0F, 6.0F)
              .sound(BlockSoundSets.METAL)
              .noOcclusion());
  public static final Block FIRE_HYDRANT =
      new FireHydrantBlock(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, FireHydrantBlock.ID)))
              .mapColor(MapColor.COLOR_RED)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL)
              .noOcclusion());
  public static final Block FIRE_CABINET =
      new FireCabinetBlock(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, FireCabinetBlock.ID)))
              .mapColor(MapColor.COLOR_RED)
              .requiresCorrectToolForDrops()
              .strength(2.0F, 6.0F)
              .sound(BlockSoundSets.METAL)
              .noOcclusion());

  protected FireStationBlocks() {}
}

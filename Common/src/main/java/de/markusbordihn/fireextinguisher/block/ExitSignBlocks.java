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

package de.markusbordihn.fireextinguisher.block;

import de.markusbordihn.fireextinguisher.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ExitSignBlocks {

  public static final Block EXIT_SIGN =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_LEFT =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_LEFT)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_LEFT_DOWN =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_LEFT_DOWN)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_LEFT_UP =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_LEFT_UP)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_RIGHT =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_RIGHT)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_RIGHT_DOWN =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_RIGHT_DOWN)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_RIGHT_UP =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_RIGHT_UP)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_PLAIN_LEFT =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_PLAIN_LEFT)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));
  public static final Block EXIT_SIGN_PLAIN_RIGHT =
      new ExitSign(
          BlockBehaviour.Properties.of()
              .setId(
                  ResourceKey.create(
                      Registries.BLOCK,
                      Identifier.fromNamespaceAndPath(Constants.MOD_ID, ExitSign.ID_PLAIN_RIGHT)))
              .mapColor(MapColor.STONE)
              .requiresCorrectToolForDrops()
              .strength(3.0F, 6.0F)
              .sound(BlockSoundSets.METAL));

  protected ExitSignBlocks() {}
}

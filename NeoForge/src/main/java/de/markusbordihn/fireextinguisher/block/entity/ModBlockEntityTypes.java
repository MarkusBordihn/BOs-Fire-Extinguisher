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

package de.markusbordihn.fireextinguisher.block.entity;

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.FireCabinetBlock;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherBlock;
import de.markusbordihn.fireextinguisher.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntityTypes {

  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
      DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireCabinetBlockEntity>>
      FIRE_CABINET =
          BLOCK_ENTITY_TYPES.register(
              FireCabinetBlock.NAME,
              () ->
                  BlockEntityType.Builder.of(
                          FireCabinetBlockEntity::new, ModBlocks.FIRE_CABINET.get())
                      .build(null));
  public static final DeferredHolder<
          BlockEntityType<?>, BlockEntityType<FireExtinguisherBlockEntity>>
      FIRE_EXTINGUISHER =
          BLOCK_ENTITY_TYPES.register(
              FireExtinguisherBlock.NAME,
              () ->
                  BlockEntityType.Builder.of(
                          FireExtinguisherBlockEntity::new,
                          ModBlocks.FIRE_EXTINGUISHER.get(),
                          ModBlocks.FIRE_EXTINGUISHER_COPPER.get())
                      .build(null));

  protected ModBlockEntityTypes() {}
}

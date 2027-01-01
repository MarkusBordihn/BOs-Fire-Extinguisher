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
import de.markusbordihn.fireextinguisher.block.FireExtinguisherBlocks;
import de.markusbordihn.fireextinguisher.block.FireStationBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntityTypes {

  public static final BlockEntityType<FireCabinetBlockEntity> FIRE_CABINET =
      FabricBlockEntityTypeBuilder.create(
              FireCabinetBlockEntity::new, FireStationBlocks.FIRE_CABINET)
          .build();
  public static final BlockEntityType<FireExtinguisherBlockEntity> FIRE_EXTINGUISHER =
      FabricBlockEntityTypeBuilder.create(
              FireExtinguisherBlockEntity::new,
              FireExtinguisherBlocks.FIRE_EXTINGUISHER,
              FireExtinguisherBlocks.FIRE_EXTINGUISHER_COPPER)
          .build();

  protected ModBlockEntityTypes() {}

  public static void registerModBlockEntityTypes() {
    Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        Constants.MOD_ID_PREFIX + FireCabinetBlock.NAME,
        FIRE_CABINET);
    Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        Constants.MOD_ID_PREFIX + FireExtinguisherBlock.NAME,
        FIRE_EXTINGUISHER);
    BlockEntityTypes.register(() -> FIRE_CABINET, () -> FIRE_EXTINGUISHER);
  }
}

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

package de.markusbordihn.fireextinguisher.client.renderer;

import de.markusbordihn.fireextinguisher.Constants;
import de.markusbordihn.fireextinguisher.block.ModBlocks;
import de.markusbordihn.fireextinguisher.block.entity.ModBlockEntityTypes;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ClientRenderer {

  protected ClientRenderer() {}

  public static void registerItemProperties() {
    SelectItemModelProperties.ID_MAPPER.put(
        FireHoseNozzleProperty.ID, FireHoseNozzleProperty.TYPE);
    FireHoseSpray.setNozzleView(
        FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip);
  }

  @SubscribeEvent
  public static void setupClient(final FMLClientSetupEvent event) {
    event.enqueueWork(
        () -> {
          ModBlocks.BLOCKS
              .getEntries()
              .forEach(
                  block ->
                      ItemBlockRenderTypes.setRenderLayer(block.get(), ChunkSectionLayer.CUTOUT));
          ItemBlockRenderTypes.setRenderLayer(
              ModBlocks.FIRE_ALARM_LIGHT.get(), ChunkSectionLayer.TRANSLUCENT);
        });
  }

  @SubscribeEvent
  public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(
        ModBlockEntityTypes.FIRE_CABINET.get(), FireCabinetRenderer::new);
  }
}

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

import de.markusbordihn.fireextinguisher.block.entity.ModBlockEntityTypes;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public class ClientRenderer {

  protected ClientRenderer() {}

  public static void registerItemProperties(final FMLClientSetupEvent event) {
    event.enqueueWork(
        () -> {
          ItemProperties.register(
              ModItems.FIRE_HOSE.get(),
              FireHoseItemProperties.NOZZLE,
              FireHoseItemProperties::getNozzle);
          ItemProperties.register(
              ModItems.FIRE_HOSE.get(),
              FireHoseItemProperties.AIMED,
              FireHoseItemProperties::getAimed);
          FireHoseSpray.setNozzleView(
              FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip);
        });
  }

  public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(
        ModBlockEntityTypes.FIRE_CABINET.get(), FireCabinetRenderer::new);
  }

  public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
    event.registerItem(new FireHoseItemExtensions(), ModItems.FIRE_HOSE.get());
  }
}

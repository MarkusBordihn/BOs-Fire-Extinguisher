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
import de.markusbordihn.fireextinguisher.block.entity.ModBlockEntityTypes;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.item.ModItems;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.Holder;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ClientRenderer {

  public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
      DependentDeferredRegister.createBlockEntityRenderers(Constants.MOD_ID);
  public static final DeferredRegister<SelectItemModelProperty.Type<?, ?>> ITEM_PROPERTIES =
      DeferredRegister.create(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Constants.MOD_ID);

  public static final Holder<BlockEntityRendererProvider<?, ?>> FIRE_CABINET =
      BLOCK_ENTITY_RENDERERS.registerRenderer(
          ModBlockEntityTypes.FIRE_CABINET, FireCabinetRenderer::new);
  public static final Holder<SelectItemModelProperty.Type<?, ?>> FIRE_HOSE_NOZZLE =
      ITEM_PROPERTIES.register(
          FireHoseNozzleProperty.ID.getPath(), () -> FireHoseNozzleProperty.TYPE);

  protected ClientRenderer() {}

  public static void setupClient(final FMLClientSetupEvent event) {
    event.enqueueWork(
        () ->
            FireHoseSpray.setNozzleView(
                FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip));
  }

  public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
    event.registerItem(new FireHoseItemExtensions(), ModItems.FIRE_HOSE.get());
  }
}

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

package de.markusbordihn.fireextinguisher;

import de.markusbordihn.fireextinguisher.block.entity.BlockEntityTypes;
import de.markusbordihn.fireextinguisher.client.renderer.FireCabinetRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseLineRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseNozzleProperty;
import de.markusbordihn.fireextinguisher.client.renderer.FireHosePose;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.tabs.ModTabs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FireExtinguisherClient implements ClientModInitializer {

  protected static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  @Override
  public void onInitializeClient() {
    log.info("Initializing {} (Fabric-Client) ...", Constants.MOD_NAME);
    Constants.SPLIT_TOOLTIP_LINES = !FabricLoader.getInstance().isModLoaded("tooltipfix");

    log.info("{} Tabs ...", Constants.LOG_REGISTER_PREFIX);
    ModTabs.registerModTabs();

    log.info("{} Renderer ...", Constants.LOG_REGISTER_PREFIX);
    BlockEntityRenderers.register(BlockEntityTypes.fireCabinet(), FireCabinetRenderer::new);
    SelectItemModelProperties.ID_MAPPER.put(
        FireHoseNozzleProperty.ID, FireHoseNozzleProperty.TYPE);
    FireHoseSpray.setNozzleView(
        FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip);
    LevelRenderEvents.COLLECT_SUBMITS.register(FireExtinguisherClient::submitHoseLines);
  }

  private static void submitHoseLines(LevelRenderContext context) {
    FireHoseLineRenderer.submit(
        context.submitNodeCollector(),
        context.gameRenderer().mainCamera(),
        Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
  }
}

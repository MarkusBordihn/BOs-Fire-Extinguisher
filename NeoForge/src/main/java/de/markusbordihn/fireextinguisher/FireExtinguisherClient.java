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

import de.markusbordihn.fireextinguisher.client.renderer.ClientRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.RenderLevelEventHandler;
import de.markusbordihn.fireextinguisher.tabs.ModTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class FireExtinguisherClient {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  public FireExtinguisherClient(IEventBus modEventBus, ModContainer modContainer) {
    log.info("{} Creative Tabs ...", Constants.LOG_REGISTER_PREFIX);
    ModTabs.CREATIVE_TABS.register(modEventBus);

    log.info("{} Renderer ...", Constants.LOG_REGISTER_PREFIX);
    modEventBus.addListener(ClientRenderer::setupClient);
    modEventBus.addListener(ClientRenderer::registerItemProperties);
    modEventBus.addListener(ClientRenderer::registerRenderers);
    modEventBus.addListener(ClientRenderer::registerClientExtensions);
    NeoForge.EVENT_BUS.addListener(RenderLevelEventHandler::onExtractLevelRenderState);
    NeoForge.EVENT_BUS.addListener(RenderLevelEventHandler::onRenderHand);
  }
}

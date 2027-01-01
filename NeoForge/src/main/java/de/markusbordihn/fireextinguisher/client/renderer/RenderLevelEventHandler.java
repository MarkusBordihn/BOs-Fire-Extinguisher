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

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

public class RenderLevelEventHandler {

  protected RenderLevelEventHandler() {}

  public static void onExtractLevelRenderState(final ExtractLevelRenderStateEvent event) {
    GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
    Camera camera = event.getCamera();
    float partialTick = event.getDeltaTracker().getGameTimeDeltaPartialTick(true);
    FireHoseLineRenderer.submit(
        gameRenderer.getSubmitNodeStorage(),
        camera,
        partialTick,
        gameRenderer.getFov(camera, partialTick, true));
  }

  public static void onRenderHand(final RenderHandEvent event) {
    LocalPlayer player = Minecraft.getInstance().player;
    if (player != null
        && FireHoseHandRenderer.render(
            event.getPoseStack(),
            event.getSubmitNodeCollector(),
            event.getPackedLight(),
            event.getPartialTick(),
            player,
            event.getHand(),
            event.getItemStack(),
            event.getSwingProgress(),
            event.getEquipProgress())) {
      event.setCanceled(true);
    }
  }
}

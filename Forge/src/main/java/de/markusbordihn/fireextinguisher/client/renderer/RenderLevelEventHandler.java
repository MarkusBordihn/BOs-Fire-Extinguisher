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
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class RenderLevelEventHandler {

  protected RenderLevelEventHandler() {}

  @SubscribeEvent
  public static void onRenderTickStart(final TickEvent.RenderTickEvent.Pre event) {
    Minecraft minecraft = Minecraft.getInstance();
    GameRenderer gameRenderer = minecraft.gameRenderer;
    if (!gameRenderer.gameRenderState().shouldRenderLevel) {
      return;
    }

    SubmitNodeStorage submitNodeStorage = minecraft.levelRenderer.submitNodeStorage;
    submitNodeStorage.setUseImprovedTransparency(gameRenderer.useImprovedTransparency());
    FireHoseLineRenderer.submit(
        submitNodeStorage,
        gameRenderer.mainCamera(),
        event.timer().getGameTimeDeltaPartialTick(true));
  }

  @SubscribeEvent
  public static boolean onRenderHand(final RenderHandEvent event) {
    LocalPlayer player = Minecraft.getInstance().player;
    return player != null
        && FireHoseHandRenderer.render(
            event.getPoseStack(),
            event.getNodeCollector(),
            event.getPackedLight(),
            event.getPartialTick(),
            player,
            event.getHand(),
            event.getItemStack(),
            event.getSwingProgress(),
            event.getEquipProgress());
  }
}

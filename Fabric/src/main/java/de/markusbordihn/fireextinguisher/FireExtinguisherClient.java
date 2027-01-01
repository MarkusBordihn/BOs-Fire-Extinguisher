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

import de.markusbordihn.fireextinguisher.block.ExitSignBlocks;
import de.markusbordihn.fireextinguisher.block.FireAlarmBlocks;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherBlocks;
import de.markusbordihn.fireextinguisher.block.FireExtinguisherSignBlocks;
import de.markusbordihn.fireextinguisher.block.FireStationBlocks;
import de.markusbordihn.fireextinguisher.block.entity.BlockEntityTypes;
import de.markusbordihn.fireextinguisher.client.renderer.FireCabinetRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseItemProperties;
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseLineRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.FireHosePose;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.item.ModItems;
import de.markusbordihn.fireextinguisher.tabs.ModTabs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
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

    log.info("{} Block Layers ...", Constants.LOG_REGISTER_PREFIX);
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireExtinguisherBlocks.FIRE_EXTINGUISHER, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireExtinguisherBlocks.FIRE_EXTINGUISHER_COPPER, RenderType.cutoutMipped());

    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_SPRINKLER, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SWITCH, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SWITCH_EU, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SWITCH_JP, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_CONTROL_PANEL, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_LIGHT, RenderType.translucent());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_BELL, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SIREN, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR_SILENT, RenderType.cutoutMipped());

    BlockRenderLayerMap.INSTANCE.putBlock(ExitSignBlocks.EXIT_SIGN, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(ExitSignBlocks.EXIT_SIGN_LEFT, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_LEFT_DOWN, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_LEFT_UP, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_RIGHT, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_RIGHT_DOWN, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_RIGHT_UP, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_PLAIN_LEFT, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        ExitSignBlocks.EXIT_SIGN_PLAIN_RIGHT, RenderType.cutoutMipped());

    BlockRenderLayerMap.INSTANCE.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_LEFT, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_RIGHT, RenderType.cutoutMipped());

    BlockRenderLayerMap.INSTANCE.putBlock(FireStationBlocks.FIRE_POLE, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireStationBlocks.FIRE_HYDRANT, RenderType.cutoutMipped());
    BlockRenderLayerMap.INSTANCE.putBlock(
        FireStationBlocks.FIRE_CABINET, RenderType.cutoutMipped());

    log.info("{} Renderer ...", Constants.LOG_REGISTER_PREFIX);
    BlockEntityRenderers.register(BlockEntityTypes.fireCabinet(), FireCabinetRenderer::new);
    ItemProperties.register(
        ModItems.FIRE_HOSE, FireHoseItemProperties.NOZZLE, FireHoseItemProperties::getNozzle);
    ItemProperties.register(
        ModItems.FIRE_HOSE, FireHoseItemProperties.AIMED, FireHoseItemProperties::getAimed);
    FireHoseSpray.setNozzleView(
        FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip);
    WorldRenderEvents.AFTER_ENTITIES.register(
        context ->
            FireHoseLineRenderer.render(
                context.matrixStack(),
                context.camera().getPosition(),
                context.tickCounter().getGameTimeDeltaPartialTick(true)));
  }
}

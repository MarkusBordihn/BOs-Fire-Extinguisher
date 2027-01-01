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
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseLineRenderer;
import de.markusbordihn.fireextinguisher.client.renderer.FireHoseNozzleProperty;
import de.markusbordihn.fireextinguisher.client.renderer.FireHosePose;
import de.markusbordihn.fireextinguisher.hose.FireHoseSpray;
import de.markusbordihn.fireextinguisher.mixin.GameRendererAccessor;
import de.markusbordihn.fireextinguisher.tabs.ModTabs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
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

    log.info("{} Block Layers ...", Constants.LOG_REGISTER_PREFIX);
    BlockRenderLayerMap.putBlock(
        FireExtinguisherBlocks.FIRE_EXTINGUISHER, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireExtinguisherBlocks.FIRE_EXTINGUISHER_COPPER, ChunkSectionLayer.CUTOUT);

    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_SPRINKLER, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_SWITCH, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_SWITCH_EU, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_SWITCH_JP, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireAlarmBlocks.FIRE_ALARM_CONTROL_PANEL, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_LIGHT, ChunkSectionLayer.TRANSLUCENT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_BELL, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireAlarmBlocks.FIRE_ALARM_SIREN, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireAlarmBlocks.FIRE_ALARM_SMOKE_DETECTOR_SILENT, ChunkSectionLayer.CUTOUT);

    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_LEFT, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_LEFT_DOWN, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_LEFT_UP, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_RIGHT, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_RIGHT_DOWN, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_RIGHT_UP, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_PLAIN_LEFT, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(ExitSignBlocks.EXIT_SIGN_PLAIN_RIGHT, ChunkSectionLayer.CUTOUT);

    BlockRenderLayerMap.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_LEFT, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(
        FireExtinguisherSignBlocks.FIRE_EXTINGUISHER_SIGN_RIGHT, ChunkSectionLayer.CUTOUT);

    BlockRenderLayerMap.putBlock(FireStationBlocks.FIRE_POLE, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireStationBlocks.FIRE_HYDRANT, ChunkSectionLayer.CUTOUT);
    BlockRenderLayerMap.putBlock(FireStationBlocks.FIRE_CABINET, ChunkSectionLayer.CUTOUT);

    log.info("{} Renderer ...", Constants.LOG_REGISTER_PREFIX);
    BlockEntityRenderers.register(BlockEntityTypes.fireCabinet(), FireCabinetRenderer::new);
    SelectItemModelProperties.ID_MAPPER.put(
        FireHoseNozzleProperty.ID, FireHoseNozzleProperty.TYPE);
    FireHoseSpray.setNozzleView(
        FireHosePose::isSeenInFirstPerson, FireHosePose::getThirdPersonNozzleTip);
    WorldRenderEvents.END_EXTRACTION.register(FireExtinguisherClient::submitHoseLines);
  }

  private static void submitHoseLines(WorldExtractionContext context) {
    GameRenderer gameRenderer = context.gameRenderer();
    Camera camera = context.camera();
    float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(true);
    FireHoseLineRenderer.submit(
        gameRenderer.getSubmitNodeStorage(),
        camera,
        partialTick,
        ((GameRendererAccessor) gameRenderer)
            .fireExtinguisher$getFieldOfView(camera, partialTick, true));
  }
}

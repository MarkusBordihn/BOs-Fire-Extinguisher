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

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IEnvironment;
import de.markusbordihn.fireextinguisher.block.ModBlocks;
import de.markusbordihn.fireextinguisher.block.entity.BlockEntityTypes;
import de.markusbordihn.fireextinguisher.block.entity.ModBlockEntityTypes;
import de.markusbordihn.fireextinguisher.client.renderer.ClientRenderer;
import de.markusbordihn.fireextinguisher.config.Config;
import de.markusbordihn.fireextinguisher.debug.DebugManager;
import de.markusbordihn.fireextinguisher.gametest.ModGameTests;
import de.markusbordihn.fireextinguisher.item.ModBlockItems;
import de.markusbordihn.fireextinguisher.item.ModItems;
import de.markusbordihn.fireextinguisher.sounds.ModSoundEvents;
import de.markusbordihn.fireextinguisher.tabs.ModTabs;
import java.util.Optional;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Constants.MOD_ID)
public class FireExtinguisher {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  public FireExtinguisher(FMLJavaModLoadingContext context) {
    final var modBusGroup = context.getModBusGroup();

    log.info("{} Debug Manager ...", Constants.LOG_REGISTER_PREFIX);
    Optional<String> version =
        Launcher.INSTANCE.environment().getProperty(IEnvironment.Keys.VERSION.get());
    if (version.isPresent() && "MOD_DEV".equals(version.get())) {
      DebugManager.setDevelopmentEnvironment(true);
    }
    DebugManager.checkForDebugLogging(Constants.LOG_NAME);

    log.info("{} Constants ...", Constants.LOG_REGISTER_PREFIX);
    Constants.GAME_DIR = FMLPaths.GAMEDIR.get();
    Constants.CONFIG_DIR = FMLPaths.CONFIGDIR.get();
    Constants.IS_FORGE = true;

    log.info("{} Configuration ...", Constants.LOG_REGISTER_PREFIX);
    Config.register();

    log.info("{} Blocks ...", Constants.LOG_REGISTER_PREFIX);
    ModBlocks.BLOCKS.register(modBusGroup);

    log.info("{} Block Entity Types ...", Constants.LOG_REGISTER_PREFIX);
    ModBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modBusGroup);
    BlockEntityTypes.register(
        ModBlockEntityTypes.FIRE_CABINET, ModBlockEntityTypes.FIRE_EXTINGUISHER);

    log.info("{} Block Items ...", Constants.LOG_REGISTER_PREFIX);
    ModBlockItems.ITEMS.register(modBusGroup);

    log.info("{} Items ...", Constants.LOG_REGISTER_PREFIX);
    ModItems.ITEMS.register(modBusGroup);

    log.info("{} Sound Events ...", Constants.LOG_REGISTER_PREFIX);
    ModSoundEvents.SOUNDS.register(modBusGroup);

    log.info("{} Creative Tabs ...", Constants.LOG_REGISTER_PREFIX);
    ModTabs.CREATIVE_TABS.register(modBusGroup);

    log.debug("{} Game Test Functions ...", Constants.LOG_REGISTER_PREFIX);
    ModGameTests.register(modBusGroup);

    if (FMLEnvironment.dist.isClient()) {
      log.info("{} Renderer ...", Constants.LOG_REGISTER_PREFIX);
      RegisterEvent.getBus(modBusGroup).addListener(ClientRenderer::registerRenderers);
      FMLClientSetupEvent.getBus(modBusGroup).addListener(ClientRenderer::setupClient);
    }
  }
}

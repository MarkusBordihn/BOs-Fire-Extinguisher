# Changelog for Fire Extinguisher (1.21.11)

## Note

This change log includes the summarized changes.
For the full changelog, please go to the [GitHub History][history] instead.

### 9.3.0

- Fixed #19 by detecting and extinguishing the flames of the Burnt mod.
- Fixed fire alarm light and control panel staying on when wired with redstone dust.
- Fixed fire alarm staying off after a server restart while the fire is still burning.
- Fixed fire extinguisher ignoring its cooldown on mobs and players.
- Fixed exit signs not attaching to walls below Y=0.
- Fixed missing chain texture on hanging exit signs.
- Fixed blocks rendering without transparency on Forge with fast graphics.
- Fixed fire axe not stripping logs and scraping copper.
- Fixed missing hint that fire armor only works with the matching helmet.
- Fixed fire extinguishers losing their wear, name and enchantments when placed and broken.
- Changed fire extinguishers to briefly chill other players instead of stopping them.
- Changed fire extinguishers to stay in place when pushed by a piston.
- Changed fire sprinklers to water farmland and crops (`fireSprinklerWateringEnabled`).
- Added fire hose for the fire hydrant with a jet for distant fires and a spray for crops.
- Added fire cabinet that stores a fire hose and one more item behind glass.
- Added filling buckets and bottles at the fire hydrant (`fireHydrantWaterSourceEnabled`).
- Added config options for fire hose length, range, knockback and crop growth.
- Improved textures of blocks, items and fire armor.
- Improved fire sprinklers with a water burst and rain sound.

### 9.2.0

- Fixed fire detection loading distant chunks when large radii are configured.
- Added client tests for fire extinguishers, fire armor, fire alarms, creative tabs and blocks.
- Updated the tested NeoForge version to 21.11.48, which fixes three network vulnerabilities.

### 9.1.1

- Fixed item tooltips crashing dedicated Fabric servers.
- Fixed fire extinguisher signs rendering without transparency on Fabric.
- Added additional unit and game tests.

### 9.1.0

- Fixed #16 by extinguishing soul fire, soul campfires and modded fire blocks via tag or config.
- Fixed #3 by adding a fire alarm control panel that triggers nearby alarms without redstone wiring.
- Fixed #10 by adding an EU style fire alarm call point.
- Fixed #17 by adding a Japanese fire alarm push button and exit signs without a direction arrow.
- Fixed #13 by adding the Turkish translation from PR #14.
- Fixed exit sign and fire extinguisher sign drops, recipes and recipe book unlocks.
- Fixed smoke detector alarm turning off too early and triggering right after placement.
- Fixed light fire armor showing the tooltip text of the heavy fire armor.
- Fixed fire extinguisher spray particles staying invisible when spraying at close range.
- Fixed distorted textures and edge bleeding on signs, fire pole, hydrant and copper extinguisher.
- Fixed a possible dedicated server crash caused by item tooltip handling.
- Changed fire extinguisher spraying to use the item cooldown (`fireExtinguisherCooldownTicks`).
- Changed exit sign and fire extinguisher sign recipe ids; old recipe book unlocks are re-granted.
- Added fire pole to slide down without fall damage; sneak to hold on (`firePoleSlideSpeed`).
- Added fire hydrant to refill used fire extinguishers (`fireHydrantRefillEnabled`).
- Added fire alarm light that flashes red when powered or triggered by the control panel.
- Added redstone output and config options to the fire alarm control panel and light.
- Added `extinguishable` block tag and `extinguishableBlocks` config for custom fire blocks.
- Added Turkish and Chinese translations for the new blocks, tooltips and messages.
- Improved fire alarm tooltips to be shorter and fixed their wording.
- Improved fire armor and fire extinguisher cooldowns to be tracked per player.
- Improved tooltip line breaks to follow the real text width instead of the character count.

### 9.0.0

- Fixed critical thread-safety issue with fire armor cooldowns on multiplayer servers.
- Fixed smoke detector not triggering immediately after placement.
- Fixed fire sprinkler searching in wrong position and missing nearby fires.
- Fixed fire extinguisher interaction returning wrong result causing unwanted actions.
- Fixed fire axe sound only playing client-side instead of for all players.
- Fixed missing 3d sound attenuation for sounds.
- Removed campfire detection from smoke detectors to prevent false alarms.
- Added config validation to prevent negative radius values causing silent failures.
- Added armor duration stacking: wearing multiple armor pieces now multiplies fire protection
  duration.
- Improved code quality by simplifying boolean checks throughout codebase.
- Code refactoring and performance improvements.

### 8.3.0

- Fixed Fire Alarm Smoke Detector texture bleeding with shaders.
- Fixed issues where fire extinguishing foam is not visible for others.
- Fixed smaller rendering issues with the Replay Mod.

### 8.2.0

- Fixed consistent tooltip line wrapping in Fabric when TooltipFix mod is not present.
- Fixed some important sounds only playing on the client side.
- Fixed Fire Axt is not working on campfires.
- Moved some specific Fire Extinguisher logic to the server side.
- Added debug command to help with troubleshooting and lower logging outputs.
- Code refactoring and performance improvements.

### 8.1.0

- Added Chinese (zh_cn, zh_hk, zh_tw) translations. Special thanks to @Raaay-Fung.

### 8.0.0

- Fixed #9 by correct formatting recipes for 1.21.x.
- Fixed #4 by adding recipe advancements to unlock the crafting recipes.
- Added automatic game tests for blocks, block items, items and loot tables.
- Simplified Fire Extinguisher sign recipe.
- Fixed smaller issues and improved performance.
- Updated documentation and logo.

### 7.0.0

- Added simple game tests.
- Fixed some minor bugs and improved performance.
- Replaced `forge-config-api-port` with simple config file.

### 6.4.0

- Code refactoring for 1.20.6.
- Added NeoForge support.
- Fixed smaller issues with the smoke detector.

### 6.3.0

- Smaller bug fixes and improvements.

### 6.2.0

- Added lightweight fire armor.
- Fixed rotation of fire sprinkler.

### 6.1.0

- Added Fire Sprinkler Block
- Added Fire Alarm Bell Block
- Added Fire Alarm Siren Block
- Added Fire Alarm Switch Block
- Added Smoke Detector Block
- Added Smoke Detector (silent) Block
- Added Copper Fire Extinguisher Item
- Improved textures and models

### 6.0.0

- Refactored code and improved performance
- Added Fabric port

[history]: https://github.com/MarkusBordihn/BOs-Fire-Extinguisher/commits/

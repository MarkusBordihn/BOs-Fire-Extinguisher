# 🧯 Fire Extinguisher and more - Stop the Fire

[![Fire Extinguisher Versions](http://cf.way2muchnoise.eu/versions/Minecraft_567225_all.svg)](https://www.curseforge.com/minecraft/mc-mods/fire-extinguisher)

[![Download on CurseForge](http://cf.way2muchnoise.eu/title/567225.svg)](https://www.curseforge.com/minecraft/mc-mods/fire-extinguisher)
[![Fire Extinguisher Downloads](http://cf.way2muchnoise.eu/full_567225_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/fire-extinguisher)

[![Download on Modrinth](https://img.shields.io/badge/dynamic/json?labelColor=black&color=grey&label=&query=title&url=https://api.modrinth.com/v2/project/GlhPy70K&style=flat&logo=modrinth)](https://modrinth.com/mod/fire-extinguisher)
[![Fire Extinguisher Downloads](https://img.shields.io/badge/dynamic/json?labelColor=black&color=grey&label=&suffix=%20downloads&query=downloads&url=https://api.modrinth.com/v2/project/GlhPy70K&style=flat&logo=modrinth)](https://modrinth.com/mod/fire-extinguisher)

[![Report an Issue](https://img.shields.io/badge/dynamic/json?label=Report%20an%20Issue%20%2F%20Bug%20%2F%20Crash%20%2F%20Feature%20Request&labelColor=black&color=grey&query=title&url=https://api.modrinth.com/v2/project/GlhPy70K&style=flat&logo=github)][issues]

[![Wiki](https://img.shields.io/badge/dynamic/json?label=Wiki&labelColor=black&color=grey&query=title&url=https://api.modrinth.com/v2/project/CgGEe1h3&style=flat&logo=github)][wiki]

![Fire Extinguisher][logo]

The Fire Extinguisher and More mod adds extinguishers, fire alarms, sprinklers and safety signs to
fight and prevent fires.

## Features

- **Fire Extinguisher (Normal and Copper):** Put out fire, soul fire, campfires and modded fire
  blocks. Both variants work the same, the copper one is a decorative alternative.
- **Fire Hydrant:** Connect a fire hose, fill buckets and bottles without limit or refill a used fire
  extinguisher with a right-click.
- **Fire Hose:** Right-click a fire hydrant to connect or disconnect it, then hold the right mouse
  button to spray. Sneak and right-click the air to switch between the jet for distant fires and the
  spray that waters farmland and crops. The hose comes off when you walk too far away.
- **Fire Cabinet:** Wall cabinet for a fire hose and one more item of any kind, such as a fire axe.
- **Fire Pole:** Slide down from the top floor of your fire station without fall damage.
- **Fire Axe:** Remove the fire around a block by right-clicking it or breaking it.
- **Fire-Protecting Armor (Helmet, Chestplate, Leggings, Boots):** Two variants, Heavy and Light,
  with different protection and movement speed. The helmet is required, each further piece of the
  same variant extends the protection.
- **Fire Alarm Control Panel:** Connect smoke detectors and alarm switches to bells, sirens, lights
  and sprinklers within a configurable radius without redstone wiring. Panel and light emit a
  redstone signal while the alarm is active.
- **Fire Alarm Bell, Siren, Light, and Switch:** Raise the alarm by redstone or by hand. Switches
  come as classic, EU call point and Japanese push button variants.
- **Fire Sprinkler and Smoke Detector:** Detect fire and put it out automatically. Active sprinklers
  also water the farmland below.
- **Fire Extinguisher Location Signs and Exit Location Signs:** Mark extinguishers and escape
  routes, including emergency exit signs without a direction arrow.
- **Configuration File:** Adjust cooldowns, ranges and toggles.

## 🔥 Modded Fire Blocks

Fire blocks from other mods are extinguished automatically when they extend the vanilla fire block
or are listed in the `minecraft:fire` block tag. Blocks in the `burnt:fire` tag of the Burnt mod are
supported as well. Other blocks can be added by a data pack via the
`fire_extinguisher:extinguishable` block tag or by listing their ids in the `extinguishableBlocks`
config option, e.g. `extinguishableBlocks=burnt:copper_fire,minecraft:magma_block`.

## ⚙️ Configuration

The config file offers these additional options:

- `fireExtinguisherCooldownTicks`: Delay between two sprays of the fire extinguisher.
- `fireAlarmControlPanelRadiusX/Y/Z`: Range of the fire alarm control panel, `0` disables it.
- `fireAlarmControlPanelLatching`: Keep the alarm active until the control panel is reset by hand.
- `firePoleSlideSpeed`: Sliding speed of the fire pole in blocks per second.
- `fireHydrantRefillEnabled`: Allow refilling fire extinguishers at the fire hydrant.
- `fireHydrantWaterSourceEnabled`: Allow filling buckets and bottles at the fire hydrant.
- `fireHoseLength`: Length of the fire hose in blocks, `5` to `16`.
- `fireHoseJetRange`, `fireHoseSprayRange`: Range of the jet and the spray in blocks, `1` to `32`.
- `fireHoseJetKnockback`: How strongly the jet pushes mobs and players away, `0` to `20`. The default
  is `3`, `0` disables it.
- `fireHoseGrowthChance`: Chance in percent that watered crops get an extra growth tick, `0` disables
  it.
- `fireSprinklerWateringEnabled`: Let active fire sprinklers water farmland and crops.

## ℹ️ More Information

See the [wiki] for details on every item and block.

[logo]: Common/src/main/resources/logo.png

[wiki]: https://github.com/MarkusBordihn/BOs-Fire-Extinguisher/wiki

[issues]: https://github.com/MarkusBordihn/BOs-Fire-Extinguisher/issues

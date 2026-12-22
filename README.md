# Auto Mace - Minecraft Fabric Mod (1.21.4)

An advanced client-side Minecraft Fabric mod designed for combat enthusiasts who love executing devastating Mace smash attacks. **Auto Mace** automatically detects when you are falling or targeting entities and instantly equips your Mace for maximum smash damage!

## Features

- **Smart Fall Detection**: Automatically switches to your Mace when falling over 1.2 blocks and looking at a living target.
- **Multiple Modes**:
  - `SMART_FALL`: Switches when falling with a target in range.
  - `INSTANT_SWITCH`: Instantly equips Mace when attacking or targeting.
  - `HIGH_DROP`: Reserved for heavy smash drops (>= 2.5 blocks fall distance).
- **Inventory & Hotbar Support**: Automatically finds your Mace whether it's in your hotbar or main inventory.
- **Keybindings**:
  - `M` (Default): Toggle Auto Mace on/off.
  - `N` (Default): Cycle through Auto Mace operating modes.
- **GitHub Actions CI/CD**: Fully automated build workflow generating the release `.jar`.

## Keybindings & Controls

| Key | Action |
| `M` | Toggle Auto Mace ON / OFF |
| `N` | Switch Auto Mace Mode |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/) for Minecraft 1.21.4.
2. Install [Fabric API](https://modrinth.com/mod/fabric-api) into your `mods` folder.
3. Drop the compiled `auto-mace-1.0.0.jar` into your `.minecraft/mods` folder.

# EnchantmentLimiter

A high-performance, lightweight, and professional enchantment limitation plugin for Spigot 1.21.4+.

## Features
- **Global Limits**: Set maximum levels for every vanilla enchantment (including 1.21+ Density, Breach, Wind Burst).
- **Intelligent Anvil Logic**: Prevents upgrades but allows pre-existing over-leveled items to be combined (Scenario C compliance).
- **Natural Acquisition Blocking**: Automatically strips or caps enchantments from Loot Tables, Fishing, Mob Drops, and Villager Trades.
- **Interactive GUI**: Manage all limits in-game via a paginated editor.
- **I18n Support**: Fully customizable messages via `messages.yml`.
- **Developer API**: Easy integration for other plugins to read current limits.
- **Performance Optimized**: Thread-safe operations and asynchronous configuration saving.

## Commands & Permissions
- `/enchantlimiter` (Alias: `/el`): Opens the GUI editor.
  - Permission: `enchantmentlimiter.admin`
- `/el reload`: Reloads configuration and language files.
  - Permission: `enchantmentlimiter.admin`
- **Bypass**: Users with `enchantmentlimiter.bypass` ignore all restrictions.

## Configuration
All limits are stored in `config.yml`. Setting a level to `0` completely disables the enchantment.

## Installation
1. Drop the jar into your `plugins` folder.
2. Restart your server.
3. Configure your limits via `/el` or `config.yml`.

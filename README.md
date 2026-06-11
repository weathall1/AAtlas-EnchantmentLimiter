# 🛡️ AAtlas EnchantmentLimiter

![Version](https://img.shields.io/badge/version-1.0.0-green.svg)
![Platform](https://img.shields.io/badge/platform-Paper%20/%20Spigot-gold.svg)
![Java](https://img.shields.io/badge/java-21%2B-orange.svg)

**AAtlas EnchantmentLimiter** is a high-performance, lightweight enchantment limitation plugin for Spigot 1.21.4+. It allows server owners to strictly control enchantment levels across all acquisition methods, ensuring game balance and a fair PvP environment.

---

## ✨ Features

- **Global Limits**: Set maximum levels for every vanilla enchantment (including 1.21+ Density, Breach, Wind Burst).
- **Intelligent Anvil Logic**: Prevents upgrades beyond limits while allowing pre-existing over-leveled items to be combined safely.
- **Natural Acquisition Blocking**: Automatically caps or strips illegal enchantments from Loot Tables, Fishing, Mob Drops, Villager Trades, and Enchanting Tables.
- **Interactive GUI Editor**: Manage all enchantment limits in-game via a paginated editor menu.
- **Performance Optimized**: Built with thread-safe operations and asynchronous configuration management to ensure zero impact on server TPS.
- **I18n Ready**: Fully customizable messages and multi-language support.

---

## 🎮 Commands & Permissions

| Command | Description | Permission Node | Default |
| :--- | :--- | :--- | :--- |
| `/enchantlimiter` | Open the GUI limit editor | `aatlas.enchantmentlimiter.admin` | `op` |
| `/el reload` | Reload the plugin configuration | `aatlas.enchantmentlimiter.admin` | `op` |

---

## 🔑 Permissions Reference

### Bypass Node
*   `aatlas.enchantmentlimiter.bypass` - Users with this permission ignore all enchantment restrictions (Anvils, Enchanting, etc.).

---

## 🛠️ Installation

1. Download the latest `.jar` file.
2. Place it in your server's `plugins` folder.
3. Restart the server.
4. Configure your limits via `/el` or in `plugins/AAtlas-EnchantmentLimiter/config.yml`.

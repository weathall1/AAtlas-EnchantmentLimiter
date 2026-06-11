package com.aatlas.enchantmentlimiter.manager;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Handles all global configuration settings.
 */
public class ConfigManager {
    private final EnchantmentLimiter plugin;
    private String language;
    private boolean bstatsEnabled;
    private boolean loggingEnabled;
    private boolean adminNotifications;
    
    // Acquisition Settings
    private boolean enchantTableEnabled;
    private boolean lootGenerationEnabled;
    private boolean fishingEnabled;
    private boolean mobDropsEnabled;
    private boolean villagerTradingEnabled;
    private boolean anvilEnabled;

    public ConfigManager(EnchantmentLimiter plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        this.language = config.getString("settings.language", "en_US");
        this.bstatsEnabled = config.getBoolean("settings.bstats", true);
        this.loggingEnabled = config.getBoolean("settings.enable-logging", true);
        this.adminNotifications = config.getBoolean("settings.admin-notifications", true);

        this.enchantTableEnabled = config.getBoolean("acquisition-settings.enchant-table", true);
        this.lootGenerationEnabled = config.getBoolean("acquisition-settings.loot-generation", true);
        this.fishingEnabled = config.getBoolean("acquisition-settings.fishing", true);
        this.mobDropsEnabled = config.getBoolean("acquisition-settings.mob-drops", true);
        this.villagerTradingEnabled = config.getBoolean("acquisition-settings.villager-trading", true);
        this.anvilEnabled = config.getBoolean("acquisition-settings.anvil", true);
    }

    public String getLanguage() { return language; }
    public boolean isBstatsEnabled() { return bstatsEnabled; }
    public boolean isLoggingEnabled() { return loggingEnabled; }
    public boolean isAdminNotifications() { return adminNotifications; }

    public boolean isEnchantTableEnabled() { return enchantTableEnabled; }
    public boolean isLootGenerationEnabled() { return lootGenerationEnabled; }
    public boolean isFishingEnabled() { return fishingEnabled; }
    public boolean isMobDropsEnabled() { return mobDropsEnabled; }
    public boolean isVillagerTradingEnabled() { return villagerTradingEnabled; }
    public boolean isAnvilEnabled() { return anvilEnabled; }
}

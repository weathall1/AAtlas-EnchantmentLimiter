package com.aatlas.enchantmentlimiter;

import com.aatlas.enchantmentlimiter.commands.MainCommand;
import com.aatlas.enchantmentlimiter.listeners.AnvilListener;
import com.aatlas.enchantmentlimiter.listeners.NaturalAcquisitionListener;
import com.aatlas.enchantmentlimiter.manager.ConfigManager;
import com.aatlas.enchantmentlimiter.manager.GUIManager;
import com.aatlas.enchantmentlimiter.manager.LanguageManager;
import com.aatlas.enchantmentlimiter.manager.EnchantmentRegistry;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entry point for the EnchantmentLimiter plugin.
 */
public class EnchantmentLimiter extends JavaPlugin {

    private ConfigManager configManager;
    private LanguageManager languageManager;
    private EnchantmentRegistry enchantmentRegistry;
    private GUIManager guiManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        // Initialize Core Managers
        this.configManager = new ConfigManager(this);
        this.languageManager = new LanguageManager(this);
        this.enchantmentRegistry = new EnchantmentRegistry(this);
        this.guiManager = new GUIManager(this);

        // Optional Metrics (bStats)
        if (configManager.isBstatsEnabled()) {
            int pluginId = 20000; // Placeholder ID
            new Metrics(this, pluginId);
            getLogger().info("Metrics (bStats) enabled.");
        }
        
        // Register Command & Tab Completer
        MainCommand mainCommand = new MainCommand(this);
        getCommand("enchantlimiter").setExecutor(mainCommand);
        getCommand("enchantlimiter").setTabCompleter(mainCommand);

        // Register Event Listeners
        getServer().getPluginManager().registerEvents(new NaturalAcquisitionListener(this), this);
        getServer().getPluginManager().registerEvents(new AnvilListener(this), this);
        getServer().getPluginManager().registerEvents(guiManager, this);

        getLogger().info("========================================");
        getLogger().info(" EnchantmentLimiter Enabled (Refactored)");
        getLogger().info(" Registered Enchantments: " + enchantmentRegistry.getRegisteredCount());
        getLogger().info("========================================");
    }

    public void reloadAll() {
        configManager.reload();
        languageManager.reload();
        enchantmentRegistry.loadLimits();
    }

    public ConfigManager getConfigManager() { return configManager; }
    public LanguageManager getLanguageManager() { return languageManager; }
    public EnchantmentRegistry getEnchantmentRegistry() { return enchantmentRegistry; }
    public GUIManager getGuiManager() { return guiManager; }
}

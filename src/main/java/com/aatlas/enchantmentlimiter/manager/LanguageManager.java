package com.aatlas.enchantmentlimiter.manager;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Map;

/**
 * Manages multi-language support by loading files from the /lang/ directory.
 */
public class LanguageManager {
    private final EnchantmentLimiter plugin;
    private FileConfiguration langConfig;

    public LanguageManager(EnchantmentLimiter plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * Reloads the language file based on the config setting.
     */
    public void reload() {
        String langCode = plugin.getConfigManager().getLanguage();
        File langFolder = new File(plugin.getDataFolder(), "lang");
        
        if (!langFolder.exists()) {
            langFolder.mkdirs();
        }

        File langFile = new File(langFolder, langCode + ".yml");
        if (!langFile.exists()) {
            if (plugin.getResource("lang/" + langCode + ".yml") != null) {
                plugin.saveResource("lang/" + langCode + ".yml", false);
            } else {
                plugin.getLogger().warning("Language resource lang/" + langCode + ".yml not found in jar.");
            }
        }

        langConfig = YamlConfiguration.loadConfiguration(langFile);
        
        // Fallback to English if file is empty or missing
        if (langConfig.getKeys(false).isEmpty() && !langCode.equals("en_US")) {
            plugin.getLogger().warning("Language file " + langCode + ".yml not found. Falling back to en_US.");
            langFile = new File(langFolder, "en_US.yml");
            if (!langFile.exists()) {
                if (plugin.getResource("lang/en_US.yml") != null) {
                    plugin.saveResource("lang/en_US.yml", false);
                }
            }
            langConfig = YamlConfiguration.loadConfiguration(langFile);
        }
    }

    public String getMessage(String path) {
        String msg = langConfig.getString(path, "Missing message: " + path);
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    public String getMessage(String path, Map<String, String> placeholders) {
        String msg = getMessage(path);
        for (var entry : placeholders.entrySet()) {
            msg = msg.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return msg;
    }
}

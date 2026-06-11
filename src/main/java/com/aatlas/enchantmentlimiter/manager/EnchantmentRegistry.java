package com.aatlas.enchantmentlimiter.manager;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import com.aatlas.enchantmentlimiter.api.EnchantmentRestrictEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles the registration and thread-safe storage of enchantment limits.
 */
public class EnchantmentRegistry {
    private final EnchantmentLimiter plugin;
    private final Map<Enchantment, Integer> enchantmentLimits = new ConcurrentHashMap<>();

    public EnchantmentRegistry(EnchantmentLimiter plugin) {
        this.plugin = plugin;
        loadLimits();
    }

    /**
     * Loads enchantment limits from the configuration file.
     * Supports both "SHARPNESS" and "minecraft:sharpness" or "plugin:custom_ench".
     */
    public void loadLimits() {
        enchantmentLimits.clear();
        var section = plugin.getConfig().getConfigurationSection("enchantment-limits");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                NamespacedKey nsKey;
                if (key.contains(":")) {
                    nsKey = NamespacedKey.fromString(key.toLowerCase());
                } else {
                    nsKey = NamespacedKey.minecraft(key.toLowerCase());
                }

                if (nsKey != null) {
                    Enchantment enchantment = Registry.ENCHANTMENT.get(nsKey);
                    if (enchantment != null) {
                        enchantmentLimits.put(enchantment, section.getInt(key));
                    }
                }
            }
        }
    }

    /**
     * Checks if an enchantment should be restricted and fires the API event.
     * @return The allowed level. Returns -1 if the restriction was cancelled by another plugin.
     */
    public int checkAndGetLimit(String source, Enchantment enchantment, int currentLevel) {
        int limit = getMaxLevel(enchantment);
        if (currentLevel <= limit) return currentLevel;

        EnchantmentRestrictEvent event = new EnchantmentRestrictEvent(source, enchantment, currentLevel, limit);
        plugin.getServer().getPluginManager().callEvent(event);

        if (event.isCancelled()) return currentLevel;
        return event.getNewLevel();
    }

    /**
     * Updates an enchantment limit and saves it asynchronously to the config.
     * @param enchantment The enchantment to limit.
     * @param level The max level (0 to disable, -1 to remove limit).
     */
    public void updateLimitAsync(Enchantment enchantment, int level) {
        if (level < 0) {
            enchantmentLimits.remove(enchantment);
            plugin.getConfig().set("enchantment-limits." + enchantment.getKey().getKey().toUpperCase(), null);
        } else {
            enchantmentLimits.put(enchantment, level);
            plugin.getConfig().set("enchantment-limits." + enchantment.getKey().getKey().toUpperCase(), level);
        }
        
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, plugin::saveConfig);
    }

    public int getMaxLevel(Enchantment enchantment) {
        return enchantmentLimits.getOrDefault(enchantment, 255);
    }

    public Map<Enchantment, Integer> getActiveLimits() {
        return Collections.unmodifiableMap(enchantmentLimits);
    }

    public int getRegisteredCount() {
        return enchantmentLimits.size();
    }
}

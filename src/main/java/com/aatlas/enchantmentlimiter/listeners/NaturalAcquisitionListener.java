package com.aatlas.enchantmentlimiter.listeners;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

/**
 * Listener for all natural ways of obtaining enchantments (Loot, Fishing, Trading, Enchanting).
 */
public class NaturalAcquisitionListener implements Listener {

    private final EnchantmentLimiter plugin;

    public NaturalAcquisitionListener(EnchantmentLimiter plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        if (!plugin.getConfigManager().isEnchantTableEnabled()) return;
        if (event.getEnchanter().hasPermission("aatlas.enchantmentlimiter.bypass")) return;

        event.getEnchantsToAdd().entrySet().removeIf(entry -> {
            int allowedLevel = plugin.getEnchantmentRegistry().checkAndGetLimit("EnchantTable", entry.getKey(), entry.getValue());
            if (allowedLevel < entry.getValue()) {
                logAudit("EnchantTable", entry.getKey(), entry.getValue(), allowedLevel);
                if (allowedLevel > 0) {
                    entry.setValue(allowedLevel);
                    return false; // Keep but capped
                }
                return true; // Remove entirely
            }
            return false;
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onLootGenerate(LootGenerateEvent event) {
        if (!plugin.getConfigManager().isLootGenerationEnabled()) return;
        event.getLoot().forEach(item -> processItem(item, "Loot:" + event.getWorld().getName()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (!plugin.getConfigManager().isFishingEnabled()) return;
        if (event.getCaught() instanceof org.bukkit.entity.Item itemEntity) {
            processItem(itemEntity.getItemStack(), "Fishing:" + event.getPlayer().getName());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (!plugin.getConfigManager().isMobDropsEnabled()) return;
        if (event.getEntityType() == org.bukkit.entity.EntityType.PLAYER) return;
        event.getDrops().forEach(drop -> processItem(drop, "MobDrop:" + event.getEntityType().name()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onVillagerAcquireTrade(VillagerAcquireTradeEvent event) {
        if (!plugin.getConfigManager().isVillagerTradingEnabled()) return;
        if (hasIllegalEnchantments(event.getRecipe().getResult())) {
            event.setCancelled(true);
            logAudit("VillagerTrade", null, -1, -1);
        }
    }

    private void processItem(ItemStack item, String source) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        boolean modified = false;

        if (meta instanceof EnchantmentStorageMeta storage) {
            Map<Enchantment, Integer> enchants = new HashMap<>(storage.getStoredEnchants());
            for (var entry : enchants.entrySet()) {
                int allowed = plugin.getEnchantmentRegistry().checkAndGetLimit(source, entry.getKey(), entry.getValue());
                if (allowed < entry.getValue()) {
                    logAudit(source, entry.getKey(), entry.getValue(), allowed);
                    storage.removeStoredEnchant(entry.getKey());
                    if (allowed > 0) storage.addStoredEnchant(entry.getKey(), allowed, true);
                    modified = true;
                }
            }
        } else {
            Map<Enchantment, Integer> enchants = new HashMap<>(meta.getEnchants());
            for (var entry : enchants.entrySet()) {
                int allowed = plugin.getEnchantmentRegistry().checkAndGetLimit(source, entry.getKey(), entry.getValue());
                if (allowed < entry.getValue()) {
                    logAudit(source, entry.getKey(), entry.getValue(), allowed);
                    meta.removeEnchant(entry.getKey());
                    if (allowed > 0) meta.addEnchant(entry.getKey(), allowed, true);
                    modified = true;
                }
            }
        }

        if (modified) item.setItemMeta(meta);
    }

    private boolean hasIllegalEnchantments(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        Map<Enchantment, Integer> enchants = (meta instanceof EnchantmentStorageMeta s) ? s.getStoredEnchants() : meta.getEnchants();
        for (var entry : enchants.entrySet()) {
            if (entry.getValue() > plugin.getEnchantmentRegistry().getMaxLevel(entry.getKey())) return true;
        }
        return false;
    }

    private void logAudit(String source, Enchantment enchantment, int oldLevel, int newLevel) {
        if (!plugin.getConfigManager().isLoggingEnabled()) return;
        Map<String, String> vars = new HashMap<>();
        vars.put("enchant", enchantment != null ? enchantment.getKey().getKey().toUpperCase() : "Unknown");
        vars.put("old", String.valueOf(oldLevel));
        vars.put("new", String.valueOf(newLevel));
        vars.put("source", source);
        plugin.getLogger().info(plugin.getLanguageManager().getMessage("audit-log", vars));
    }
}

package com.aatlas.enchantmentlimiter.listeners;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;

/**
 * Logic for restricting enchantment combinations in an Anvil.
 */
public class AnvilListener implements Listener {

    private final EnchantmentLimiter plugin;

    public AnvilListener(EnchantmentLimiter plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!plugin.getConfigManager().isAnvilEnabled()) return;
        if (event.getView().getPlayer().hasPermission("aatlas.enchantmentlimiter.bypass")) return;

        ItemStack left = event.getInventory().getItem(0);
        ItemStack right = event.getInventory().getItem(1);
        ItemStack result = event.getResult();

        if (result == null || left == null || right == null) return;

        ItemMeta resultMeta = result.getItemMeta();
        if (resultMeta == null) return;

        Map<Enchantment, Integer> leftEnchants = getEnchantments(left);
        Map<Enchantment, Integer> rightEnchants = getEnchantments(right);
        Map<Enchantment, Integer> resultEnchants = getEnchantments(result);

        boolean modified = false;

        for (var entry : resultEnchants.entrySet()) {
            Enchantment enchantment = entry.getKey();
            int currentLevel = entry.getValue();
            int limit = plugin.getEnchantmentRegistry().getMaxLevel(enchantment);

            int leftLevel = leftEnchants.getOrDefault(enchantment, 0);
            int rightLevel = rightEnchants.getOrDefault(enchantment, 0);

            // Logic: Only cap if BOTH inputs were within limit
            if (leftLevel <= limit && rightLevel <= limit && currentLevel > limit) {
                int allowed = plugin.getEnchantmentRegistry().checkAndGetLimit("Anvil", enchantment, currentLevel);
                if (allowed < currentLevel) {
                    applyEnchantment(resultMeta, enchantment, allowed);
                    modified = true;
                }
            }
        }

        if (modified) {
            result.setItemMeta(resultMeta);
            event.setResult(result);
        }
    }

    private Map<Enchantment, Integer> getEnchantments(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof EnchantmentStorageMeta storage) return storage.getStoredEnchants();
        return meta != null ? meta.getEnchants() : Map.of();
    }

    private void applyEnchantment(ItemMeta meta, Enchantment enchantment, int level) {
        if (level <= 0) {
            if (meta instanceof EnchantmentStorageMeta storage) storage.removeStoredEnchant(enchantment);
            else meta.removeEnchant(enchantment);
            return;
        }
        if (meta instanceof EnchantmentStorageMeta storage) storage.addStoredEnchant(enchantment, level, true);
        else meta.addEnchant(enchantment, level, true);
    }
}

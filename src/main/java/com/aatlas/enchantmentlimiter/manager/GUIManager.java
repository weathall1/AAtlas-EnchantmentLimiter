package com.aatlas.enchantmentlimiter.manager;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages all GUI-related operations, including inventory creation and event handling.
 */
public class GUIManager implements Listener {

    private final EnchantmentLimiter plugin;
    private final Map<UUID, Integer> activeUserPages = new HashMap<>();

    public GUIManager(EnchantmentLimiter plugin) {
        this.plugin = plugin;
    }

    /**
     * Opens the enchantment limit editor for a player.
     * @param player The player to open the editor for.
     * @param pageIndex The page index (starting from 0).
     */
    public void openEditor(Player player, int pageIndex) {
        LanguageManager lang = plugin.getLanguageManager();
        Map<String, String> vars = Map.of("page", String.valueOf(pageIndex + 1));
        
        Inventory inventory = Bukkit.createInventory(null, 54, lang.getMessage("gui.title", vars));
        
        List<Enchantment> enchantments = Registry.ENCHANTMENT.stream()
                .sorted((a, b) -> a.getKey().getKey().compareTo(b.getKey().getKey()))
                .toList();

        int startIndex = pageIndex * 45;
        int endIndex = Math.min(startIndex + 45, enchantments.size());

        for (int i = startIndex; i < endIndex; i++) {
            Enchantment enchantment = enchantments.get(i);
            int limit = plugin.getEnchantmentRegistry().getMaxLevel(enchantment);
            
            ItemStack icon = new ItemStack(limit == 0 ? Material.BARRIER : 
                             (limit < 255 ? Material.ENCHANTED_BOOK : Material.BOOK));
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.AQUA + enchantment.getKey().getKey().toUpperCase());
                List<String> lore = new ArrayList<>();
                lore.add(lang.getMessage("gui.current-limit", Map.of("level", limit >= 255 ? "UNLIMITED" : String.valueOf(limit))));
                if (limit == 0) lore.add(lang.getMessage("gui.disabled"));
                lore.add("");
                lore.add(lang.getMessage("gui.left-click"));
                lore.add(lang.getMessage("gui.right-click"));
                lore.add(lang.getMessage("gui.shift-click"));
                meta.setLore(lore);
                icon.setItemMeta(meta);
            }
            inventory.setItem(i - startIndex, icon);
        }

        if (pageIndex > 0) inventory.setItem(45, createNavButton(lang.getMessage("gui.nav-prev")));
        if (endIndex < enchantments.size()) inventory.setItem(53, createNavButton(lang.getMessage("gui.nav-next")));

        activeUserPages.put(player.getUniqueId(), pageIndex);
        player.openInventory(inventory);
    }

    private ItemStack createNavButton(String text) {
        ItemStack arrow = new ItemStack(Material.ARROW);
        ItemMeta meta = arrow.getItemMeta();
        if (meta != null) meta.setDisplayName(text);
        arrow.setItemMeta(meta);
        return arrow;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String viewTitle = event.getView().getTitle();
        LanguageManager lang = plugin.getLanguageManager();
        String baseTitle = ChatColor.stripColor(lang.getMessage("gui.title", Map.of("page", "")));
        
        if (!viewTitle.contains(baseTitle)) return;
        
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        int currentPage = activeUserPages.getOrDefault(player.getUniqueId(), 0);

        // Navigation logic
        if (clickedItem.getType() == Material.ARROW) {
            String displayName = clickedItem.getItemMeta().getDisplayName();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
            if (displayName.equals(lang.getMessage("gui.nav-next"))) {
                openEditor(player, currentPage + 1);
            } else if (displayName.equals(lang.getMessage("gui.nav-prev"))) {
                openEditor(player, currentPage - 1);
            }
            return;
        }

        // Enchantment Logic
        if (!clickedItem.hasItemMeta()) return;
        String enchantmentKey = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName()).toLowerCase();
        Enchantment enchantment = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(enchantmentKey));
        if (enchantment == null) return;

        int currentLimit = plugin.getEnchantmentRegistry().getMaxLevel(enchantment);
        if (event.isShiftClick()) {
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 0.5f, 1.5f);
            plugin.getEnchantmentRegistry().updateLimitAsync(enchantment, -1);
        } else if (event.isLeftClick()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f, 1.5f);
            plugin.getEnchantmentRegistry().updateLimitAsync(enchantment, currentLimit >= 255 ? 1 : currentLimit + 1);
        } else if (event.isRightClick()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_COW_BELL, 0.5f, 1.0f);
            plugin.getEnchantmentRegistry().updateLimitAsync(enchantment, Math.max(0, (currentLimit >= 255 ? 5 : currentLimit - 1)));
        }

        openEditor(player, currentPage); 
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        activeUserPages.remove(event.getPlayer().getUniqueId());
    }
}

package com.aatlas.enchantmentlimiter.commands;

import com.aatlas.enchantmentlimiter.EnchantmentLimiter;
import com.aatlas.enchantmentlimiter.manager.LanguageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Handles command execution for EnchantmentLimiter.
 */
public class MainCommand implements CommandExecutor, TabCompleter {

    private final EnchantmentLimiter plugin;

    public MainCommand(EnchantmentLimiter plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LanguageManager lang = plugin.getLanguageManager();

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("enchantmentlimiter.admin")) {
                sender.sendMessage(lang.getMessage("prefix") + lang.getMessage("no-permission"));
                return true;
            }
            plugin.reloadAll();
            sender.sendMessage(lang.getMessage("prefix") + lang.getMessage("reload-success"));
            return true;
        }

        if (sender instanceof Player player && player.hasPermission("enchantmentlimiter.admin")) {
            plugin.getGuiManager().openEditor(player, 0);
        } else {
            sender.sendMessage(lang.getMessage("prefix") + lang.getMessage("no-permission"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("enchantmentlimiter.admin")) {
            return List.of("reload");
        }
        return List.of();
    }
}

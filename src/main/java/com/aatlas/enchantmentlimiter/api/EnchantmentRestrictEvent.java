package com.aatlas.enchantmentlimiter.api;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired when an enchantment is about to be restricted (capped or removed).
 * Other plugins can cancel this event to bypass the restriction.
 */
public class EnchantmentRestrictEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled = false;
    
    private final String source;
    private final Enchantment enchantment;
    private final int oldLevel;
    private int newLevel;

    public EnchantmentRestrictEvent(String source, Enchantment enchantment, int oldLevel, int newLevel) {
        this.source = source;
        this.enchantment = enchantment;
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
    }

    public String getSource() { return source; }
    public Enchantment getEnchantment() { return enchantment; }
    public int getOldLevel() { return oldLevel; }
    public int getNewLevel() { return newLevel; }
    public void setNewLevel(int newLevel) { this.newLevel = newLevel; }

    @Override
    public boolean isCancelled() { return cancelled; }
    @Override
    public void setCancelled(boolean cancel) { this.cancelled = cancel; }
    @Override
    public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}

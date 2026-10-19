package dev.lyvt.lyplus.api;

import dev.lyvt.lyplus.LyPlusSettings;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/** Public addon contract. Register during addon onEnable(), unregister onDisable(). */
public interface LyPlusAddon {
    String getAddonId();
    String getDisplayName();
    String getVersion();
    Material getIcon();
    /** Optional item in the settings content area (slots 9..44). */
    default int getSettingsSlot() { return -1; }
    default void renderSettings(Player player, Inventory inventory, LyPlusSettings core) {}
    /** Return true when the click was handled. */
    default boolean onSettingsClick(Player player, int slot, LyPlusSettings core) { return false; }
    default void openAddonMenu(Player player) {}
    default void reloadAddonConfig() {}
}

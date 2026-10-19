package dev.lyvt.lyplus.gui;

import dev.lyvt.lyplus.LyPlusSettings;
import dev.lyvt.lyplus.api.LyPlusAddon;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SettingsMenu implements Listener {
    private final LyPlusSettings core;
    private final String[] filterKeys = {"global-chat", "server-messages", "player-messages"};
    private final Material[] filterIcons = {Material.BOOK, Material.PAPER, Material.WRITABLE_BOOK};

    private static final class MenuHolder implements InventoryHolder {
        private Inventory inventory;
        private final Map<Integer, String> filters = new HashMap<>();
        private final Map<Integer, String> addons = new HashMap<>();
        @Override public Inventory getInventory() { return inventory; }
    }

    public SettingsMenu(LyPlusSettings core) { this.core = core; }
    public boolean isViewing(Player player) {
        return player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder;
    }
    public void open(Player player) {
        MenuHolder holder = new MenuHolder();
        Inventory inv = org.bukkit.Bukkit.createInventory(holder, 54, core.color(core.msg("gui-title")));
        holder.inventory = inv;
        for (int i = 0; i < filterKeys.length; i++) {
            String key = filterKeys[i];
            int slot = core.getConfig().getInt("slots." + key, 10 + i * 2);
            if (slot < 9 || slot >= 45 || holder.filters.containsKey(slot)) {
                core.getLogger().warning("Invalid/duplicate setting slot " + slot + " for " + key);
                continue;
            }
            holder.filters.put(slot, key);
            core.addBoolItem(inv, slot, filterIcons[i], core.msg(key), key, player);
        }
        for (LyPlusAddon addon : core.getAddonRegistry().all()) {
            int slot = addon.getSettingsSlot();
            if (slot >= 9 && slot < 45 && !holder.filters.containsKey(slot) && !holder.addons.containsKey(slot)) {
                holder.addons.put(slot, addon.getAddonId());
            }
            try { addon.renderSettings(player, inv, core); }
            catch (Exception ex) { core.getLogger().warning("Addon GUI render failed for " + addon.getAddonId() + ": " + ex.getMessage()); }
        }
        int nav = 45;
        for (LyPlusAddon addon : core.getAddonRegistry().all()) {
            if (nav > 53) break;
            holder.addons.put(nav, addon.getAddonId());
            Material icon = addon.getIcon() == null ? Material.NETHER_STAR : addon.getIcon();
            inv.setItem(nav, core.createItem(icon, "&b" + addon.getDisplayName(), List.of("&7v" + addon.getVersion(), core.msg("addon-click"))));
            nav++;
        }
        core.fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);
        player.openInventory(inv);
    }

    @EventHandler public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);
        if (event.getClickedInventory() != event.getView().getTopInventory()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int slot = event.getRawSlot();
        String filter = holder.filters.get(slot);
        if (filter != null) {
            core.updateBool(player, filter, !core.getBoolSetting(player, filter));
            core.playSound(player, Sound.UI_BUTTON_CLICK);
            core.send(player, "toggle-saved");
            open(player);
            return;
        }
        String id = holder.addons.get(slot);
        LyPlusAddon addon = core.getAddonRegistry().get(id);
        if (addon != null) {
            try {
                if (slot >= 45) addon.openAddonMenu(player);
                else if (!addon.onSettingsClick(player, slot, core)) addon.openAddonMenu(player);
            } catch (Exception ex) {
                core.getLogger().warning("Addon GUI click failed for " + id + ": " + ex.getMessage());
            }
        }
    }
    @EventHandler public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) event.setCancelled(true);
    }
}

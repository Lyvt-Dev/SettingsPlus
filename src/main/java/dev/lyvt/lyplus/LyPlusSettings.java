package dev.lyvt.lyplus;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.lyvt.lyplus.api.AddonRegistry;
import dev.lyvt.lyplus.api.LyPlusAddon;
import dev.lyvt.lyplus.data.PlayerData;
import dev.lyvt.lyplus.data.PlayerDataStore;
import dev.lyvt.lyplus.gui.SettingsMenu;
import dev.lyvt.lyplus.listener.ChatFilterListener;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("UnstableApiUsage")
public final class LyPlusSettings extends JavaPlugin {
    private static LyPlusSettings instance;
    private final AddonRegistry addonRegistry = new AddonRegistry();
    private PlayerDataStore playerStore;
    private SettingsMenu settingsMenu;
    private ChatFilterListener chatFilters;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        playerStore = new PlayerDataStore(this);
        playerStore.load();
        settingsMenu = new SettingsMenu(this);
        Bukkit.getPluginManager().registerEvents(settingsMenu, this);
        chatFilters = new ChatFilterListener(this);
        chatFilters.registerIfAvailable();
        playerStore.startAutoSave();
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            LiteralCommandNode<CommandSourceStack> root = Commands.literal("settings")
                .requires(source -> source.getSender().hasPermission("settings.use"))
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    if (sender instanceof Player player) settingsMenu.open(player);
                    else send(sender, "players-only");
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("addons").executes(ctx -> {
                    listAddons(ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("reload")
                    .requires(source -> source.getSender().hasPermission("settings.admin"))
                    .executes(ctx -> {
                        reloadAll();
                        send(ctx.getSource().getSender(), "reload-done");
                        return Command.SINGLE_SUCCESS;
                    }))
                .build();
            event.registrar().register(root, "Ly+ player preferences", List.of("s", "prefs", "preferences"));
        });
        getLogger().info("Ly+ Settings v" + getPluginMeta().getVersion() + " enabled. Developed by Lyvt-Dev.");
    }

    @Override
    public void onDisable() {
        if (chatFilters != null) chatFilters.unregister();
        if (playerStore != null) playerStore.close();
        addonRegistry.clear();
        instance = null;
    }

    public static LyPlusSettings getInstance() { return instance; }
    public AddonRegistry getAddonRegistry() { return addonRegistry; }

    public void reloadAll() {
        reloadConfig();
        if (chatFilters != null) chatFilters.refresh();
        for (LyPlusAddon addon : addonRegistry.all()) {
            try { addon.reloadAddonConfig(); }
            catch (Exception ex) { getLogger().warning("Addon reload failed for " + addon.getAddonId() + ": " + ex.getMessage()); }
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (settingsMenu.isViewing(player)) settingsMenu.open(player);
        }
    }

    private void listAddons(CommandSender sender) {
        send(sender, "addons-title");
        if (addonRegistry.all().isEmpty()) send(sender, "addons-empty");
        for (LyPlusAddon addon : addonRegistry.all()) {
            sender.sendMessage(color("&7- &b" + addon.getDisplayName() + " &8v" + addon.getVersion()));
        }
    }

    public PlayerData getPlayerData(Player player) { return playerStore.get(player.getUniqueId()); }
    public PlayerData getPlayerData(UUID playerId) { return playerStore.get(playerId); }
    public boolean getBoolSetting(Player player, String key) { return getPlayerData(player).getBool(key, false); }
    public int getIntSetting(Player player, String key) { return getPlayerData(player).getInt(key, 0); }
    public void updateBool(Player player, String key, boolean value) {
        getPlayerData(player).setBool(key, value);
        playerStore.markDirty();
    }
    public void updateInt(Player player, String key, int value) {
        getPlayerData(player).setInt(key, value);
        playerStore.markDirty();
    }
    public void updateAddonData(Player player, String key, String value) {
        getPlayerData(player).setAddonData(key, value);
        playerStore.markDirty();
    }

    public Inventory createInventory(int slots, String title) {
        return Bukkit.createInventory(null, slots, color(title));
    }
    public ItemStack createItem(Material material, String title, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(color(title));
        List<Component> loreComponents = new ArrayList<>();
        for (String line : lore) loreComponents.add(color(line));
        meta.lore(loreComponents);
        item.setItemMeta(meta);
        return item;
    }
    public void fillBackground(Inventory inventory, Material material) {
        ItemStack item = createItem(material, " ", List.of());
        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, item);
        }
    }
    public void addBoolItem(Inventory inventory, int slot, Material material, String title, String key, Player player) {
        String state = msg(getBoolSetting(player, key) ? "state-on" : "state-off");
        inventory.setItem(slot, createItem(material, title, List.of(state, msg("click-to-toggle"))));
    }
    public void addCycleItem(Inventory inventory, int slot, Material material, String title, String key, Player player, int maxExclusive) {
        int count = Math.max(1, maxExclusive);
        int value = Math.floorMod(getIntSetting(player, key), count);
        inventory.setItem(slot, createItem(material, title, List.of("&7" + value + " / " + (count - 1), msg("click-to-toggle"))));
    }
    public void playSound(Player player, Sound sound) {
        if (getConfig().getBoolean("sounds.enabled", true)) player.playSound(player.getLocation(), sound, 0.7f, 1.1f);
    }
    public String msg(String key) {
        String lang = getConfig().getString("language", "en");
        String path = "messages." + lang + "." + key;
        return getConfig().getString(path, getConfig().getString("messages.en." + key, key));
    }
    public Component color(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(text.replace('&', '§'));
    }
    public void send(CommandSender sender, String key) {
        sender.sendMessage(color(getConfig().getString("prefixes.core", "&8[&bLy+&8] &f") + msg(key)));
    }
}

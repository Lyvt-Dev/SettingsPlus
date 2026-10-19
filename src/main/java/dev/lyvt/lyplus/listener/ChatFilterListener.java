package dev.lyvt.lyplus.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import dev.lyvt.lyplus.LyPlusSettings;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Packet filters prevent delivery to one player without muting other recipients. */
public final class ChatFilterListener {
    private final LyPlusSettings core;
    private PacketAdapter listener;
    public ChatFilterListener(LyPlusSettings core) { this.core = core; }
    public void registerIfAvailable() {
        if (!core.getConfig().getBoolean("chat-filters.enabled", true)) return;
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) {
            core.getLogger().warning("ProtocolLib not found - chat filters are disabled; all other features remain available.");
            return;
        }
        listener = new PacketAdapter(core, ListenerPriority.NORMAL,
                PacketType.Play.Server.CHAT, PacketType.Play.Server.SYSTEM_CHAT) {
            @Override public void onPacketSending(PacketEvent event) {
                Player player = event.getPlayer();
                if (player == null || !player.isOnline()) return;
                if (core.getBoolSetting(player, "global-chat")) {
                    event.setCancelled(true);
                    return;
                }
                if (event.getPacketType() == PacketType.Play.Server.CHAT) {
                    if (core.getBoolSetting(player, "player-messages")) event.setCancelled(true);
                    return;
                }
                if (!core.getBoolSetting(player, "server-messages")) return;
                String needle = core.getConfig().getString("chat-filters.server-prefix", "[Server]");
                if (needle == null || needle.isBlank()) return;
                // ProtocolLib's wrapped components normally stringify to serialized JSON.
                // Only suppress messages which demonstrably contain the configured prefix.
                try {
                    boolean overlay = !event.getPacket().getBooleans().getValues().isEmpty()
                            && Boolean.TRUE.equals(event.getPacket().getBooleans().read(0));
                    if (overlay) return;
                    String component = event.getPacket().getChatComponents().getValues().toString();
                    if (component.contains(needle)) event.setCancelled(true);
                } catch (Exception ex) {
                    // Do not hide messages when a packet cannot be classified safely.
                }
            }
        };
        ProtocolLibrary.getProtocolManager().addPacketListener(listener);
        core.getLogger().info("ProtocolLib packet-based chat filters enabled.");
    }
    public void refresh() { unregister(); registerIfAvailable(); }
    public void unregister() {
        if (listener != null && Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
            ProtocolLibrary.getProtocolManager().removePacketListener(listener);
        }
        listener = null;
    }
}

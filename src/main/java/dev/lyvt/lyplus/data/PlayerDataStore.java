package dev.lyvt.lyplus.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PlayerDataStore {
    private static final Type TYPE = new TypeToken<Map<String, PlayerData>>() {}.getType();
    private final JavaPlugin plugin;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<UUID, PlayerData> players = new ConcurrentHashMap<>();
    private final Path file;
    private final ExecutorService writer = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "lyplus-data-writer");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicBoolean dirty = new AtomicBoolean();
    private BukkitTask task;

    public PlayerDataStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = plugin.getDataFolder().toPath().resolve("data.json");
    }
    public void load() {
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file)) {
            Map<String, PlayerData> loaded = gson.fromJson(reader, TYPE);
            if (loaded == null) return;
            for (var entry : loaded.entrySet()) {
                try {
                    if (entry.getValue() != null) players.put(UUID.fromString(entry.getKey()), entry.getValue());
                } catch (IllegalArgumentException ignored) { }
            }
            plugin.getLogger().info("Loaded player settings for " + players.size() + " players.");
        } catch (Exception ex) {
            plugin.getLogger().severe("Unable to load data.json: " + ex.getMessage());
            try {
                Files.move(file, file.resolveSibling("data.json.corrupt-" + System.currentTimeMillis()), StandardCopyOption.REPLACE_EXISTING);
                plugin.getLogger().warning("Unreadable data was moved aside, not deleted.");
            } catch (IOException failure) {
                plugin.getLogger().severe("Could not back up corrupted data: " + failure.getMessage());
            }
        }
    }
    public PlayerData get(UUID id) { return players.computeIfAbsent(id, ignored -> new PlayerData()); }
    public void markDirty() { dirty.set(true); }
    public void startAutoSave() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (dirty.getAndSet(false)) queueSave();
        }, 100L, 100L);
    }
    private Map<String, PlayerData> snapshot() {
        Map<String, PlayerData> copy = new HashMap<>();
        players.forEach((id, data) -> copy.put(id.toString(), data.copy()));
        return copy;
    }
    private void queueSave() {
        Map<String, PlayerData> copy = snapshot();
        writer.submit(() -> save(copy));
    }
    private void save(Map<String, PlayerData> copy) {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling("data.json.tmp");
            try (Writer out = Files.newBufferedWriter(temp)) { gson.toJson(copy, TYPE, out); }
            try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            dirty.set(true);
            plugin.getLogger().severe("Saving player data failed: " + ex.getMessage());
        }
    }
    public void close() {
        if (task != null) task.cancel();
        queueSave();
        writer.shutdown();
        try {
            if (!writer.awaitTermination(20, TimeUnit.SECONDS)) plugin.getLogger().severe("Timed out flushing player data.");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}

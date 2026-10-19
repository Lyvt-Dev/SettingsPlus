package dev.lyvt.lyplus.api;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe registry. Bukkit GUI access remains on the server thread. */
public final class AddonRegistry {
    private final Map<String, LyPlusAddon> addons = new ConcurrentHashMap<>();
    public boolean register(LyPlusAddon addon) {
        if (addon == null || addon.getAddonId() == null || !addon.getAddonId().matches("[A-Za-z0-9_-]{2,64}"))
            throw new IllegalArgumentException("Addon ID must be 2-64 alphanumeric/underscore/hyphen characters");
        return addons.putIfAbsent(addon.getAddonId().toLowerCase(Locale.ROOT), addon) == null;
    }
    public boolean unregister(String id) { return id != null && addons.remove(id.toLowerCase(Locale.ROOT)) != null; }
    public LyPlusAddon get(String id) { return id == null ? null : addons.get(id.toLowerCase(Locale.ROOT)); }
    public List<LyPlusAddon> all() { return addons.values().stream().sorted(java.util.Comparator.comparing(LyPlusAddon::getAddonId)).toList(); }
    public void clear() { addons.clear(); }
}

package dev.lyvt.lyplus.data;

import java.util.HashMap;
import java.util.Map;

/** Player preferences are shared between the core and all addons. */
public final class PlayerData {
    private Map<String, Boolean> booleans = new HashMap<>();
    private Map<String, Integer> integers = new HashMap<>();
    private Map<String, String> addonData = new HashMap<>();
    public synchronized boolean getBool(String key, boolean fallback) {
        return booleans == null ? fallback : booleans.getOrDefault(key, fallback);
    }
    public synchronized int getInt(String key, int fallback) {
        return integers == null ? fallback : integers.getOrDefault(key, fallback);
    }
    public synchronized String getAddonData(String key) {
        return addonData == null ? null : addonData.get(key);
    }
    public synchronized void setBool(String key, boolean value) {
        if (booleans == null) booleans = new HashMap<>();
        booleans.put(key, value);
    }
    public synchronized void setInt(String key, int value) {
        if (integers == null) integers = new HashMap<>();
        integers.put(key, value);
    }
    public synchronized void setAddonData(String key, String value) {
        if (addonData == null) addonData = new HashMap<>();
        if (value == null) addonData.remove(key);
        else addonData.put(key, value);
    }
    public synchronized PlayerData copy() {
        PlayerData copy = new PlayerData();
        if (booleans != null) copy.booleans.putAll(booleans);
        if (integers != null) copy.integers.putAll(integers);
        if (addonData != null) copy.addonData.putAll(addonData);
        return copy;
    }
}

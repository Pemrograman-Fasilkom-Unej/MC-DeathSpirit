package com.darkun7.deadspirit.data;

import com.darkun7.deadspirit.DeadSpirit;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KillTrackerManager {

    private final DeadSpirit plugin;
    private final File killFolder;
    private final Map<UUID, FileConfiguration> playerDataCache = new HashMap<>();
    private final Map<UUID, UUID> aliasMap = new HashMap<>(); // Bedrock UUID -> Java UUID

    public KillTrackerManager(DeadSpirit plugin) {
        this.plugin = plugin;
        this.killFolder = new File(plugin.getDataFolder(), "kills");
        if (!killFolder.exists()) killFolder.mkdirs();
    }

    private File getPlayerFile(UUID uuid) {
        return new File(killFolder, uuid + ".yml");
    }

    public UUID resolveUUID(UUID uuid) {
        return aliasMap.getOrDefault(uuid, uuid);
    }

    private FileConfiguration loadPlayerData(UUID uuid) {
        // Return cached version if available
        if (playerDataCache.containsKey(uuid)) {
            return playerDataCache.get(uuid);
        }

        OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
        String name = player.getName(); // May be null (especially for Bedrock or offline)

        // Try to resolve alias by matching player names
        if (name != null) {
            for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
                if (offline.getName() != null && offline.getName().equalsIgnoreCase(name)) {
                    UUID existingUUID = offline.getUniqueId();
                    if (!existingUUID.equals(uuid)) {
                        aliasMap.put(uuid, existingUUID); // map Bedrock -> Java
                        uuid = existingUUID;
                        break;
                    }
                }
            }
        }

        // Load player file and cache it
        File file = getPlayerFile(uuid);
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        playerDataCache.put(uuid, config);
        return config;
    }

    public FileConfiguration getPlayerData(UUID uuid) {
        UUID resolved = resolveUUID(uuid);
        if (playerDataCache.containsKey(resolved)) {
            return playerDataCache.get(resolved);
        } else {
            return loadPlayerData(resolved);
        }
    }

    public int getKillCount(UUID uuid, String world, String entityType) {
        FileConfiguration config = getPlayerData(uuid);
        return config.getInt(world + "." + entityType, 0);
    }

    public void addKill(UUID uuid, String world, String entityType) {
        FileConfiguration config = getPlayerData(uuid);
        String path = world + "." + entityType;
        config.set(path, config.getInt(path, 0) + 1);
        save(uuid);
    }

    public void save(UUID uuid) {
        UUID resolved = resolveUUID(uuid); // add this!
        File file = getPlayerFile(resolved);
        FileConfiguration config = getPlayerData(resolved);
        try {
            config.save(file);
        } catch (IOException e) {
            Bukkit.getLogger().warning("[DeadSpirit] Failed to save kill data for " + resolved + ": " + e.getMessage());
        }
    }

    public void saveAll() {
        for (UUID uuid : playerDataCache.keySet()) {
            save(uuid);
        }
    }
}

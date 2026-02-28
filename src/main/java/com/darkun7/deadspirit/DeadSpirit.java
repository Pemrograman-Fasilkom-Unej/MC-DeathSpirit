package com.darkun7.deadspirit;

import com.darkun7.deadspirit.events.MobKillTracker;
import com.darkun7.deadspirit.events.PlayerDeathHandler;
import com.darkun7.deadspirit.events.EntityDropListener;
import com.darkun7.deadspirit.command.MobCodexCommand;
import com.darkun7.deadspirit.gui.KillLogGUI;
import com.darkun7.deadspirit.data.KillTrackerManager;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class DeadSpirit extends JavaPlugin {

    private static DeadSpirit instance;
    private KillTrackerManager killTrackerManager;
    private MobKillTracker mobKillTracker;

    @Override
    public void onEnable() {
        instance = this;

        // Auto-update config.yml if outdated
        String expectedVersion = "240807-prod";
        String currentVersion = getConfig().getString("config-version", "0");

        if (!expectedVersion.equals(currentVersion)) {
            getLogger().warning("Outdated config.yml detected! Backing up and regenerating...");

            File configFile = new File(getDataFolder(), "config.yml");
            File backupFile = new File(getDataFolder(), "config-old.yml");

            if (configFile.exists()) {
                configFile.renameTo(backupFile);
                getLogger().info("Old config backed up as config-old.yml.");
            }

            saveResource("config.yml", true);
            File file = new File(getDataFolder(), "mob.yml");
            if (!file.exists()) {
                saveResource("mob.yml", false);
            }
        }

        // Load config
        reloadConfig();

        // Initialize manager & tracker
        this.killTrackerManager = new KillTrackerManager(this);
        this.mobKillTracker = new MobKillTracker(this);

        // Register command
        getCommand("mobcodex").setExecutor(new MobCodexCommand(this));

        // Register events
        getServer().getPluginManager().registerEvents(mobKillTracker, this);
        getServer().getPluginManager().registerEvents(new PlayerDeathHandler(), this);
        getServer().getPluginManager().registerEvents(new KillLogGUI(this), this);
        getServer().getPluginManager().registerEvents(new EntityDropListener(), this);

        getLogger().info("DeadSpirit enabled!");
    }

    @Override
    public void onDisable() {
        if (killTrackerManager != null) {
            killTrackerManager.saveAll(); // ✅ Save all player data
        }
        getLogger().info("DeadSpirit disabled.");
    }

    public static DeadSpirit getInstance() {
        return instance;
    }

    public KillTrackerManager getKillTrackerManager() {
        return killTrackerManager;
    }

    public MobKillTracker getMobKillTracker() {
        return mobKillTracker;
    }
}

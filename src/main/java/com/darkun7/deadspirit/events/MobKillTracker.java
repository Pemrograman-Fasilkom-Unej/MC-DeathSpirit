package com.darkun7.deadspirit.events;

import com.darkun7.deadspirit.DeadSpirit;
import com.darkun7.deadspirit.data.KillTrackerManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class MobKillTracker implements Listener {

    private final KillTrackerManager killTrackerManager;

    public MobKillTracker(DeadSpirit plugin) {
        this.killTrackerManager = plugin.getKillTrackerManager();
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer == null) return;

        String world = entity.getWorld().getName();
        String entityType = entity.getType().name();
        
        killTrackerManager.addKill(killer.getUniqueId(), world, entityType);
    }
}

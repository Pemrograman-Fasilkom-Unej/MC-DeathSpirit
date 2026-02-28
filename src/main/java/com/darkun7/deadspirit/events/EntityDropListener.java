package com.darkun7.deadspirit.events;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class EntityDropListener implements Listener {

    private final Random random = new Random();

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getScoreboardTags().contains("deathspirit_emerald_drop")) {
            int amount = 1 + random.nextInt(1); // 1–3 emeralds
            event.getDrops().add(new ItemStack(Material.EMERALD, amount));
        }
    }
}

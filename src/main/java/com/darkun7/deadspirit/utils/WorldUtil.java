package com.darkun7.deadspirit.utils;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.Collection;

public class WorldUtil {

    /**
     * Finds the closest player to the given location in the same world.
     */
    public static Player getClosestPlayer(Location origin, Collection<? extends Player> players) {
        Player closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (Player player : players) {
            if (!player.getWorld().equals(origin.getWorld())) continue;

            double distance = player.getLocation().distanceSquared(origin);
            if (distance < closestDistance) {
                closest = player;
                closestDistance = distance;
            }
        }

        return closest;
    }

    /**
     * Checks if two players are within a certain radius of each other.
     */
    public static boolean arePlayersNearby(Player p1, Player p2, double radius) {
        if (!p1.getWorld().equals(p2.getWorld())) return false;
        return p1.getLocation().distanceSquared(p2.getLocation()) <= radius * radius;
    }

    /**
     * Returns the default Overworld.
     */
    public static World getOverworld() {
        return org.bukkit.Bukkit.getWorlds().get(0); // Usually the Overworld
    }
}

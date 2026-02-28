package com.darkun7.deadspirit.events;

import com.darkun7.deadspirit.DeadSpirit;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.block.Biome;

import java.util.*;

public class PlayerDeathHandler implements Listener {

    private final Random random = new Random();
    private final FileConfiguration config = DeadSpirit.getInstance().getConfig();
    private final String PREFIX_REVENANT = "§7Revenant of §f";

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        double spawnChance = config.getDouble("mob-spawn-chance", 0.3);
        if (random.nextDouble() >= spawnChance) return;

        // === Determine mob type based on biome ===
        Location deathLocation = player.getLocation();
        Biome biome = deathLocation.getBlock().getBiome();
        World.Environment environment = player.getWorld().getEnvironment();
        EntityType type;

        ItemStack mainHand = player.getInventory().getItemInMainHand();
        boolean usesBow = mainHand != null && mainHand.getType() == Material.BOW;
        boolean usesTrident = mainHand != null && mainHand.getType() == Material.TRIDENT;

        if (environment == World.Environment.NETHER) {
            EntityType[] netherTypes = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.WITHER_SKELETON};
            type = netherTypes[random.nextInt(netherTypes.length)];
        } else if (biome.toString().contains("DESERT")) {
            type = EntityType.HUSK;
        } else if (biome.toString().contains("SWAMP")) {
            type = EntityType.DROWNED;
        } else {
            // Fallback to config or default
            String configType = config.getString("mob-type", "RANDOM").toUpperCase();
            if (configType.equals("RANDOM")) {
                type = (random.nextBoolean() ? EntityType.ZOMBIE : EntityType.SKELETON);
            } else {
                type = switch (configType) {
                    case "SKELETON" -> EntityType.SKELETON;
                    case "ZOMBIE" -> EntityType.ZOMBIE;
                    default -> EntityType.ZOMBIE;
                };
            }
        }
        if (usesTrident) {
            type = EntityType.DROWNED;
        } else if (usesBow) {
            type = (biome.toString().contains("SNOW") || biome.toString().contains("FROZEN") || biome.toString().contains("ICE") ? EntityType.STRAY : EntityType.SKELETON);
        }

        // Spawn the mob
        LivingEntity mob = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), type);

        // === Armor copy ===
        ItemStack[] armor = player.getInventory().getArmorContents();
        ItemStack helmet = armor.length > 3 ? armor[3] : null;
        if (helmet == null || helmet.getType() == Material.AIR) {
            helmet = new ItemStack(Material.CHAINMAIL_HELMET); // Default helmet
        }
        armor[3] = helmet;
        mob.getEquipment().setArmorContents(armor);
        mob.getEquipment().setDropChance(EquipmentSlot.HEAD, 0f);
        mob.getEquipment().setDropChance(EquipmentSlot.CHEST, 0f);
        mob.getEquipment().setDropChance(EquipmentSlot.LEGS, 0f);
        mob.getEquipment().setDropChance(EquipmentSlot.FEET, 0f);

        // === Weapon copy ===
        mob.getEquipment().setItemInMainHand(mainHand);
        mob.getEquipment().setDropChance(EquipmentSlot.HAND, 0f);

        // === Shield copy if present ===
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand != null && offHand.getType() == Material.SHIELD) {
            mob.getEquipment().setItemInOffHand(offHand);
            mob.getEquipment().setDropChance(EquipmentSlot.OFF_HAND, 0f);
        }

        // === Effects ===
        List<String> effectNames = config.getStringList("effects");
        List<PotionEffectType> effects = new ArrayList<>();
        for (String name : effectNames) {
            PotionEffectType effect = PotionEffectType.getByName(name.toUpperCase());
            if (effect != null) effects.add(effect);
        }

        Collections.shuffle(effects);
        int min = config.getInt("min-effects", 2);
        int max = config.getInt("max-effects", 3);
        int count = min + random.nextInt(Math.max(1, (max - min + 1)));
        for (int i = 0; i < Math.min(count, effects.size()); i++) {
            mob.addPotionEffect(new PotionEffect(effects.get(i), 999999, 1));
        }

        // === Name ===
        mob.setCustomName(PREFIX_REVENANT + player.getName());
        mob.setCustomNameVisible(true);
        mob.setCanPickupItems(false);

        // Debug log
        Bukkit.getLogger().info("Spawned " + type + " at biome " + biome + " for player " + player.getName());
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Zombie || entity instanceof Skeleton || entity instanceof Stray
                || entity instanceof Husk || entity instanceof Drowned || entity instanceof WitherSkeleton))
            return;

        if (entity.getCustomName() == null || !entity.getCustomName().startsWith(PREFIX_REVENANT)) return;

        double dropChance = config.getDouble("emerald-drop-chance", 0.5);
        if (random.nextDouble() < dropChance) {
            int min = config.getInt("emerald-min", 1);
            int max = config.getInt("emerald-max", 2);
            int amount = min + random.nextInt(Math.max(1, (max - min + 1)));
            event.getDrops().add(new ItemStack(Material.EMERALD, amount));
        }
    }
}

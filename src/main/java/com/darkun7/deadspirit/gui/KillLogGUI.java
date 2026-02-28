package com.darkun7.deadspirit.gui;

import com.darkun7.deadspirit.DeadSpirit;
import com.darkun7.deadspirit.data.KillTrackerManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.stream.Collectors;

public class KillLogGUI implements Listener {

    private static final int ITEMS_PER_PAGE = 45;
    private static final List<String> WORLD_KEYS = Arrays.asList("world", "world_nether", "world_the_end");

    private final DeadSpirit plugin;
    private final KillTrackerManager killManager;
    private final Map<UUID, String> currentWorldView = new HashMap<>();
    private static final String GUI_PREFIX = "§cKill Log: §7";

    public KillLogGUI(DeadSpirit plugin) {
        this.plugin = plugin;
        this.killManager = plugin.getKillTrackerManager();
    }

    public void open(Player player, int page) {
        UUID uuid = player.getUniqueId();
        String playerName = Bukkit.getOfflinePlayer(uuid).getName();

        FileConfiguration data = killManager.getPlayerData(uuid);

        // Default to overworld
        String selectedWorld = currentWorldView.getOrDefault(uuid, "world");
        List<String> entities = data.getConfigurationSection(selectedWorld) != null
                ? new ArrayList<>(data.getConfigurationSection(selectedWorld).getKeys(false))
                : new ArrayList<>();

        int totalPages = (int) Math.ceil(entities.size() / (double) ITEMS_PER_PAGE);
        page = Math.max(0, Math.min(page, Math.max(totalPages - 1, 0)));

        Inventory gui = Bukkit.createInventory(null, 54, GUI_PREFIX + playerName + " §8(Page " + (page + 1) + ")");

        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, entities.size());

        for (int i = start; i < end; i++) {
            String entity = entities.get(i);
            int count = data.getInt(selectedWorld + "." + entity);

            String materialName = entity.toLowerCase() + "_spawn_egg";
            Material material = Material.getMaterial(materialName.toUpperCase());

            if (material == null || !material.isItem()) {
                material = Material.BARRIER;
            }

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName("§a" + toTitleCase(entity));
            meta.setLore(Arrays.asList(
                    "§7World: §f" + toTitleCase(selectedWorld.replace("_", " ")),
                    "§7Kills: §f" + count
            ));

            item.setItemMeta(meta);
            gui.addItem(item);
        }

        // World Switch Buttons
        Map<String, Material> worldIcons = Map.of(
                "world", Material.GRASS_BLOCK,
                "world_nether", Material.NETHERRACK,
                "world_the_end", Material.END_STONE
        );
        int switchSlot = 50;
        for (String worldKey : WORLD_KEYS) {
            ItemStack icon = new ItemStack(worldIcons.get(worldKey));
            ItemMeta meta = icon.getItemMeta();
            String displayName = toTitleCase(worldKey.replace("_", " "));
            if (worldKey.equals(selectedWorld)) {
                meta.setDisplayName("§a» " + displayName + " «");
            } else {
                meta.setDisplayName("§7" + displayName);
            }
            icon.setItemMeta(meta);
            gui.setItem(switchSlot++, icon);
        }

        // Navigation buttons
        // if (page > 0) {
            gui.setItem(49, makeButton(Material.ARROW, "§ePrevious Page"));
        // }
        // if (page < totalPages - 1) {
            gui.setItem(53, makeButton(Material.ARROW, "§eNext Page"));
        // }

        player.openInventory(gui);
    }

    private ItemStack makeButton(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private String toTitleCase(String input) {
        return Arrays.stream(input.split("_"))
                .map(word -> word.length() > 1
                        ? word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase()
                        : word.toUpperCase())
                .collect(Collectors.joining(" "));
    }

    public void handleClick(Player player, InventoryClickEvent event, int currentPage) {
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String title = clicked.getItemMeta().getDisplayName();
        event.setCancelled(true);

        UUID uuid = player.getUniqueId();

        if (clicked.getType() == Material.ARROW) {
            if (title.contains("Previous")) {
                open(player, currentPage - 1);
            } else if (title.contains("Next")) {
                open(player, currentPage + 1);
            }
        }

        // Handle world switch
        Map<String, Material> worldIcons = Map.of(
                "world", Material.GRASS_BLOCK,
                "world_nether", Material.NETHERRACK,
                "world_the_end", Material.END_STONE
        );
        for (Map.Entry<String, Material> entry : worldIcons.entrySet()) {
            if (clicked.getType() == entry.getValue()) {
                currentWorldView.put(uuid, entry.getKey());
                open(player, 0);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        UUID uuid = player.getUniqueId();
        String playerName = Bukkit.getOfflinePlayer(uuid).getName();
        String title = event.getView().getTitle();
        if (!title.startsWith(GUI_PREFIX)) return;

        event.setCancelled(true);
        switch (event.getClick()) {
            case SHIFT_LEFT:
            case SHIFT_RIGHT:
            case DOUBLE_CLICK:
            case NUMBER_KEY:
            case MIDDLE:
            case DROP:
            case CONTROL_DROP:
                event.setResult(org.bukkit.event.Event.Result.DENY);
                player.updateInventory();
                return;
        }

        int currentPage = 0;
        try {
            String pageStr = title.replace(GUI_PREFIX + playerName + " §8(Page " , "").replace(")", "");
            currentPage = Integer.parseInt(pageStr) - 1;
        } catch (Exception ignored) {}

        handleClick(player, event, currentPage);
    }

}

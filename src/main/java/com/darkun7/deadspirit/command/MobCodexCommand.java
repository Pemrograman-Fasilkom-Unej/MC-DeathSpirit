package com.darkun7.deadspirit.command;

import com.darkun7.deadspirit.DeadSpirit;
import com.darkun7.deadspirit.gui.KillLogGUI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MobCodexCommand implements CommandExecutor {

    private final DeadSpirit plugin;

    public MobCodexCommand(DeadSpirit plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is only for players.");
            return true;
        }

        Player target = player;

        if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                player.sendMessage("§cPlayer not found.");
                return true;
            }
        }

        KillLogGUI gui = new KillLogGUI(plugin);
        gui.open(target, 0);

        return true;
    }
}

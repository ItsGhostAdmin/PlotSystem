package de.ghost.plotsystem.warp;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelWarp implements CommandExecutor {

    private final WarpManager warpManager;

    public DelWarp(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player) sender;

        if (!player.hasPermission("warps.delete")) {
            player.sendMessage(Main.prefix + "§cDazu hast du keine Rechte!");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(Main.prefix + "Benutze: /delwarp <name>");
            return true;
        }

        warpManager.delWarp(args[0]);
        player.sendMessage(Main.prefix + "Warp §b'" + args[0] + "' §7gelöscht!");
        return true;
    }
}

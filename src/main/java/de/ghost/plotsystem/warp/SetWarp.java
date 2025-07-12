package de.ghost.plotsystem.warp;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetWarp implements CommandExecutor {

    private final WarpManager warpManager;

    public SetWarp(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return false;
        Player p = (Player) sender;

        if (!p.hasPermission("warp.set")) {
            p.sendMessage(Main.prefix + "§cDazu hast du keine Rechte!");
            return true;
        }

        if (args.length != 1) {
            p.sendMessage(Main.prefix + "Benutzung: /setwarp <name>");
            return true;
        }

        warpManager.setWarp(args[0], p.getLocation());
        p.sendMessage(Main.prefix + "Warp §b'" + args[0] + "'§7wurde gesetzt");
        return true;
    }
}

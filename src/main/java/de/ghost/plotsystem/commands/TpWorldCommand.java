package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpWorldCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player p) {
            if (p.hasPermission("citybuild.tpworld")) {
                World world = Bukkit.getWorld("citybuild");
                if (world != null) {
                    p.teleport(world.getSpawnLocation());
                } else {
                    p.sendMessage(Main.prefix + "§cCityBuild Welt nich gefunden");
                }
            }

        }
        return true;
    }
}

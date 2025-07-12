package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.util.SpawnManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnCommand implements CommandExecutor {

    private final SpawnManager spawnManager;

    public SpawnCommand(SpawnManager spawnManager) {
        this.spawnManager = spawnManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Main.prefix + "§cNur Spieler können diesen Befehl ausführen.");
            return true;
        }

        if (args.length == 0) {
            // /spawn teleport
            if (spawnManager.getSpawn() == null) {
                player.sendMessage(Main.prefix + "§cDer Spawnpunkt ist noch nicht gesetzt.");
                return true;
            }

            player.teleport(spawnManager.getSpawn());
            player.sendMessage(Main.prefix + "§aDu wurdest zum Spawn teleportiert.");
            return true;
        }

        if (args[0].equalsIgnoreCase("setspawn")) {
            if (!player.hasPermission("spawn.set")) {
                player.sendMessage(Main.prefix + "§cDafür hast du keine Rechte.");
                return true;
            }

            spawnManager.setSpawn(player.getLocation());
            player.sendMessage(Main.prefix + "§aSpawnpunkt gesetzt!");
            return true;
        }

        player.sendMessage(Main.prefix + "§cVerwendung: /spawn oder /spawn setspawn");
        return true;
    }
}
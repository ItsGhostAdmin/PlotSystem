package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GamemodeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cNur Spieler können diesen Befehl nutzen!");
            return true;
        }

        if (!player.hasPermission("citybuild.gamemodes")) {
            sender.sendMessage(Main.prefix + "Dazu hast du keine Rechte!");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage("§cBenutzung: /gm <0|1|3>");
            return true;
        }

        String mode = args[0];
        GameMode gameMode;

        switch (mode) {
            case "0" -> gameMode = GameMode.SURVIVAL;
            case "1" -> gameMode = GameMode.CREATIVE;
            case "3" -> gameMode = GameMode.SPECTATOR;
            default -> {
                player.sendMessage(Main.prefix + "Ungültiger Gamemode! Benutze 0, 1 oder 3.");
                return true;
            }
        }

        player.setGameMode(gameMode);
        player.sendMessage(Main.prefix + "Dein Gamemode wurde auf §b" + gameMode.name() + " §7gesetzt!");
        return true;
    }
}
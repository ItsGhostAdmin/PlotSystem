package de.ghost.plotsystem.economy;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class EconomyTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("eco")) {
            if (args.length == 1) {
                return List.of("set", "add", "remove");
            } else if (args.length == 2) {
                return getOnlinePlayerNames(args[1]);
            } else if (args.length == 3) {
                return List.of("1000", "2000", "10000");
            }
        }

        if (cmd.getName().equalsIgnoreCase("bank")) {
            if (args.length == 1) {
                return List.of("einzahlen", "abheben", "guthaben");
            } else if (args.length == 2) {
                return List.of("1000", "2000", "10000");
            }
        }

        return Collections.emptyList();
    }

    private List<String> getOnlinePlayerNames(String currentArg) {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase().startsWith(currentArg.toLowerCase()))
                .collect(Collectors.toList());
    }
}
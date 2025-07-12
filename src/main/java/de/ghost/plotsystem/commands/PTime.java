package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import org.bukkit.WeatherType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PTime implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Nur Spieler können den Command ausführen!");
            return true;
        }

        if (args.length != 1) {
            p.sendMessage(Main.prefix + "Verwendung: /pweather <clear|wetaher|thunder>");
            return true;
        }

        String arg = args[0].toLowerCase();

        switch (arg) {
            case "day" -> p.setPlayerTime(6000, true);
            case "night" -> p.setPlayerTime(13000, true);
            case "midnight" -> p.setPlayerTime(18000, true);
            default -> p.sendMessage(Main.prefix + "Ungültiges Wetter! Nutze: clear, rain");
        }
        p.sendMessage(Main.prefix + "Dein Wetter wurde gesetzt: §b" + arg);

        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            List<String> options = List.of("day", "night", "midnight");

            for (String option : options) {
                if (option.startsWith(partial)) {
                    completions.add(option);
                }
            }
        }

        return completions;
    }

}

package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.util.WorldGenerator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class CreateCityBuildCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String [] args) {
        if (sender.hasPermission("citybuild.cbworld")) {
            WorldGenerator.generateCityBuildWorld();
            sender.sendMessage(Main.prefix + "CityBuild Welt wurde erstellt.");
        } else {
            sender.sendMessage(Main.prefix + "Daui hast du keine Rechte!");
        }

        return true;
    }
}

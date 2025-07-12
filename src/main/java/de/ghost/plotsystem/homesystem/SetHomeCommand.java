package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetHomeCommand implements CommandExecutor {

    private final Main plugin;

    public SetHomeCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(Main.prefix + "Nur Spieler können den Command ausführen!");
            return true;
        }

        if (args.length != 1) {
            p.sendMessage(Main.prefix + "Verwendung: /sethome <name>");
            return true;
        }

        String name = args[0].toLowerCase();
        var homeManager = plugin.getHomeManager();

        if (!homeManager.getHomeNames(p).contains(name) &&
             homeManager.getHomeNames(p).size() >= homeManager.getHomeLimit(p)) {
            p.sendMessage(Main.prefix + "Du hast dein Home-Limit erreicht!");
            return true;
        }

        homeManager.setHome(p, name);
        p.sendMessage(Main.prefix + "Home §b'" + name + "' §7gesetzt!");
        return true;
    }
}

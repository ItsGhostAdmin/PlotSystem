package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomeCommand implements CommandExecutor {

    private final Main plugin;

    public HomeCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player p)) {
            sender.sendMessage(Main.prefix + "Nur Spieler können den Command ausführen!");
            return true;
        }

        if (args.length != 1) {
            p.sendMessage(Main.prefix + "Verwendung: /home <name>");
            return true;
        }

        String name = args[0].toLowerCase();
        Location loc = plugin.getHomeManager().getHome(p, name);

        if (loc == null) {
            p.sendMessage(Main.prefix + "Kein Home mit diesem Namen gefunden!");
            return true;
        }

        p.teleport(loc);
        p.sendMessage(Main.prefix + "Du wurdest zu deinem Home §b'" + name + "' §7teleportiert");
        return true;
    }
}
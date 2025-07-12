package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelHomeCommand implements CommandExecutor {

    private final Main plugin;

    public DelHomeCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player p)) {
            sender.sendMessage(Main.prefix + "Nur Spieler können diesen Befehl ausführen!");
            return true;
        }

        if (args.length != 1) {
            p.sendMessage(Main.prefix + "Verwendung: /delhome <name>");
            return true;
        }

        String name = args[0].toLowerCase();
        if (!plugin.getHomeManager().getHomeNames(p).contains(name)) {
            p.sendMessage(Main.prefix + "Dieses Home existiert nicht!");
            return true;
        }

        plugin.getHomeManager().deleteHome(p, name);
        p.sendMessage(Main.prefix + "Home §b'" + name + "' §7gelöscht!");

        return true;
    }
}
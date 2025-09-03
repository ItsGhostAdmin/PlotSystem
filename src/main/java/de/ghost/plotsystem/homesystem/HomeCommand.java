package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HomeCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler.");
            return true;
        }
        Player p = (Player) sender;
        if (args.length < 1) {
            p.sendMessage(Main.home + "Benutzung: /home <name>");
            return true;
        }
        String name = args[0].toLowerCase();
        HomeDAO dao = Main.getInstance().getHomeDAO();
        try {
            Home h = dao.getHome(p.getUniqueId().toString(), name);
            if (h == null) {
                p.sendMessage(Main.home + "Home '§b" + name + "§7' nicht gefunden.");
                return true;
            }
            if (h.toLocation() == null) {
                p.sendMessage(Main.home + "Welt nicht geladen.");
                return true;
            }
            p.teleport(h.toLocation());
            p.sendMessage(Main.home + "Teleportiert zu §b" + name + "§7'.");
        } catch (Exception e) {
            p.sendMessage(Main.home + "Fehler beim Teleportieren.");
        }
        return true;
    }
}
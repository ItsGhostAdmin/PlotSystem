package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelhomeCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler.");
            return true;
        }
        Player p = (Player) sender;
        if (args.length < 1) {
            p.sendMessage(Main.home + "Benutzung: /delhome <name>");
            return true;
        }
        String name = args[0].toLowerCase();
        HomeDAO dao = Main.getInstance().getHomeDAO();
        try {
            boolean ok = dao.deleteHome(p.getUniqueId().toString(), name);
            if (ok) {
                p.sendMessage(Main.home + "Home '§b" + name + "§7' gelöscht.");
            } else {
                p.sendMessage(Main.home + "Home '§b" + name + "§7' nicht gefunden.");
            }
        } catch (Exception e) {
            p.sendMessage(Main.home + "Fehler beim Löschen des Homes.");
        }
        return true;
    }
}
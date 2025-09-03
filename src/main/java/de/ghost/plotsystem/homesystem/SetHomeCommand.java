package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;

public class SetHomeCommand implements CommandExecutor {

    private int getMaxHomes(Player p) {
        // Read limits from homes.yml, choose the highest the player has
        int fallback = 1;
        var cfg = Main.getInstance().getHomesConfig();
        int max = fallback;
        var list = cfg.getMapList("limits");
        for (var entry : list) {
            Object permObj = entry.get("permission");
            Object maxObj = entry.get("max");
            if (permObj instanceof String && maxObj instanceof Number) {
                String perm = (String) permObj;
                int m = ((Number) maxObj).intValue();
                if (p.hasPermission(perm)) {
                    if (m > max) max = m;
                }
            }
        }
        return max;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler.");
            return true;
        }
        Player p = (Player) sender;
        if (args.length < 1) {
            p.sendMessage(Main.home + "Benutzung: /sethome <name>");
            return true;
        }
        String name = args[0].toLowerCase();
        if (!name.matches("^[a-z0-9_]{1,16}$")) {
            p.sendMessage(Main.home + "Ungültiger Name. Erlaubt: a-z 0-9 _ (max 16).");
            return true;
        }

        HomeDAO dao = Main.getInstance().getHomeDAO();
        try {
            int count = dao.countHomes(p.getUniqueId().toString());
            int limit = getMaxHomes(p);
            if (count >= limit) {
                p.sendMessage(Main.home + "Du hast das Limit deiner Homes erreicht (§b" + limit + "§7).");
                return true;
            }

            Location l = p.getLocation();
            Home home = new Home(
                    p.getUniqueId().toString(),
                    name,
                    l.getWorld().getName(),
                    l.getBlockX(),
                    l.getBlockY(),
                    l.getBlockZ(),
                    l.getYaw(),
                    l.getPitch()
            );
            dao.upsertHome(home);
            p.sendMessage(Main.home + "Home '§b" + name + "§7' gespeichert.");
        } catch (SQLException e) {
            p.sendMessage(Main.home + "Fehler beim Speichern des Homes.");
        }
        return true;
    }
}
package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.util.VanishManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Vanish implements CommandExecutor {

    private final VanishManager vanishManager;

    public Vanish(VanishManager vanishManager) {
        this.vanishManager = vanishManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Main.prefix + "Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (!player.hasPermission("vanish")) {
            player.sendMessage(Main.prefix + "Dafür hast du keine Rechte.");
            return true;
        }

        if (args.length == 0) {
            vanishManager.toggleVanish(player);
            if (vanishManager.isVanished(player)) {
                player.sendMessage(Main.prefix + "Du bist nun im Vanish-Modus.");
            } else {
                player.sendMessage(Main.prefix + "Du bist nicht mehr im Vanish-Modus.");
            }
            return true;
        }

        if (!player.hasPermission("vanish.others")) {
            player.sendMessage(Main.prefix + "Dafür hast du keine Rechte, andere Spieler zu vanishen.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(Main.prefix + "Spieler nicht gefunden.");
            return true;
        }

        vanishManager.toggleVanish(target);

        if (vanishManager.isVanished(target)) {
            player.sendMessage(Main.prefix + "§b" + target.getName() + " §7ist nun im Vanish-Modus.");
            target.sendMessage(Main.prefix + "Du wurdest von §b" + player.getName() + " §7in den Vanish-Modus versetzt.");
        } else {
            player.sendMessage(Main.prefix + "§b" + target.getName() + " §7ist nicht mehr im Vanish-Modus.");
            target.sendMessage(Main.prefix + "Du wurdest von §b" + player.getName() + "§7 aus dem Vanish-Modus genommen.");
        }

        return true;
    }
}
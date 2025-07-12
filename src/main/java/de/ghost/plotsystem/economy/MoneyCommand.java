package de.ghost.plotsystem.economy;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MoneyCommand implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        var eco = Main.getInstance().getEconomyManager();
        if (!(sender instanceof Player player)) return false;

        if (args.length == 0) {
            player.sendMessage(Main.prefix + "Dein Geld: §b" + (int) eco.getMoney(player.getUniqueId()) + "§7€");
        } else {
            Player target = Bukkit.getPlayer(args[0]);
            if (target != null) {
                player.sendMessage(Main.prefix + "§b" + target.getName() + " §7hat §b" + (int) eco.getMoney(target.getUniqueId()) + "§7€");
            } else {
                player.sendMessage(Main.prefix + "Spieler nicht gefunden.");
            }
        }
        return true;
    }
}
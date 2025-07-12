package de.ghost.plotsystem.economy;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PayCommand implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        var eco = Main.getInstance().getEconomyManager();
        if (!(sender instanceof Player player)) return false;

        if (args.length != 2) {
            player.sendMessage(Main.prefix + "Benutzung: /pay <Spieler> <Betrag>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        double amount;

        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(Main.prefix + "Ungültiger Betrag.");
            return true;
        }

        if (target == null || amount <= 0 || eco.getMoney(player.getUniqueId()) < amount) {
            player.sendMessage(Main.prefix + "Fehlerhafte Eingabe oder nicht genug Geld.");
            return true;
        }

        eco.removeMoney(player.getUniqueId(), amount);
        eco.addMoney(target.getUniqueId(), amount);

        player.sendMessage(Main.prefix + "§b" + amount + "€ §7an §b" + target.getName() + " §7gesendet.");
        target.sendMessage(Main.prefix + "Du hast §b" + amount + "€ §7von §b" + player.getName() + " §7erhalten.");
        return true;
    }
}
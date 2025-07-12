package de.ghost.plotsystem.economy;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BankCommand implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) return false;
        var eco = Main.getInstance().getEconomyManager();

        if (args.length == 0 || args[0].equalsIgnoreCase("guthaben")) {
            player.sendMessage(Main.prefix + "Bank: §b" + (int) eco.getBank(player.getUniqueId()) + "§7€");
            return true;
        }

        if (args.length == 2) {
            double betrag;
            try {
                betrag = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(Main.prefix + "Ungültiger Betrag.");
                return true;
            }

            switch (args[0].toLowerCase()) {
                case "einzahlen" -> {
                    if (eco.getMoney(player.getUniqueId()) < betrag) {
                        player.sendMessage(Main.prefix + "Nicht genug Geld.");
                        return true;
                    }
                    eco.removeMoney(player.getUniqueId(), betrag);
                    eco.addBank(player.getUniqueId(), betrag);
                    player.sendMessage(Main.prefix + "§b" + (int) betrag + "§7€ eingezahlt.");
                }
                case "abheben" -> {
                    if (eco.getBank(player.getUniqueId()) < betrag) {
                        player.sendMessage(Main.prefix + "Nicht genug auf der Bank.");
                        return true;
                    }
                    eco.removeBank(player.getUniqueId(), betrag);
                    eco.addMoney(player.getUniqueId(), betrag);
                    player.sendMessage(Main.prefix + "§b" + (int) betrag + "§7€ abgehoben.");
                }
            }
        }
        return true;
    }
}
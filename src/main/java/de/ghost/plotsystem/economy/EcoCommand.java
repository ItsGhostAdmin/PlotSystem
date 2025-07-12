package de.ghost.plotsystem.economy;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EcoCommand implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("eco.admin")) return true;
        var eco = Main.getInstance().getEconomyManager();

        if (args.length != 3) {
            sender.sendMessage(Main.prefix + "/eco <set|add|remove> <Spieler> <Betrag>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        double amount;

        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            return false;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> eco.setMoney(target.getUniqueId(), amount);
            case "add" -> eco.addMoney(target.getUniqueId(), amount);
            case "remove" -> eco.removeMoney(target.getUniqueId(), amount);
            default -> sender.sendMessage(Main.prefix + "Ungültig.");
        }
        sender.sendMessage(Main.prefix + "Erledigt.");
        return true;
    }
}
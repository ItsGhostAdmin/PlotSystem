package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPACancelCommand implements CommandExecutor {
    private final Main plugin;

    public TPACancelCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        Player player = (Player) sender;
        boolean removed = plugin.getTpaRequestManager().removeRequestsBySender(player);

        if (removed) {
            player.sendMessage(Main.tpa + "Alle offenen Teleportanfragen wurden abgebrochen.");
        } else {
            player.sendMessage(Main.tpa + "Du hast keine offenen Teleportanfragen.");
        }
        return true;
    }
}
package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPADenyCommand implements CommandExecutor {
    private final Main plugin;

    public TPADenyCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Main.tpa + "Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        Player receiver = (Player) sender;
        if (!plugin.getTpaRequestManager().hasRequest(receiver)) {
            receiver.sendMessage(Main.tpa + "Du hast keine offenen Teleportanfragen.");
            return true;
        }


        Player senderPlayer = plugin.getTpaRequestManager().getSender(receiver);
        if (senderPlayer != null && senderPlayer.isOnline()) {
            senderPlayer.sendMessage(Main.tpa + "§b" + receiver.getName() + " §7hat deine Teleportanfrage abgelehnt§r!");
        }
        receiver.sendMessage(Main.tpa + "Du hast die Teleportanfrage von §b" + senderPlayer.getName() + " §7abgelehnt§r!");

        plugin.getTpaRequestManager().removeRequest(receiver);
        return true;
    }
}
package de.ghost.plotsystem.homesystem;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

public class HomesCommand implements CommandExecutor, Listener {

    private final HomesGUI gui = new HomesGUI();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler.");
            return true;
        }
        Player p = (Player) sender;
        gui.open(p);
        return true;
    }
}
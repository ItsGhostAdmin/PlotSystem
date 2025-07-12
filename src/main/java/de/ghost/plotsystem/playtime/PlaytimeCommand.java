package de.ghost.plotsystem.playtime;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PlaytimeCommand implements CommandExecutor {

    private final PlaytimeManager playtimeManager;

    public PlaytimeCommand(PlaytimeManager playtimeManager) {
        this.playtimeManager = playtimeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl ausführen.");
            return true;
        }


        Player player = (Player) sender;
        long totalSeconds = playtimeManager.getPlaytime(player.getUniqueId());

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        player.sendMessage(Main.prefix + "Deine Spielzeit beträgt: §b" + hours + "§7h §b"+ minutes + "§7min §b" + seconds + "§7s");
        return true;
    }
}
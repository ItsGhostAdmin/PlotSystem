package de.ghost.plotsystem.listener;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ScoreboardJoin implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        var eco = Main.getInstance().getEconomyManager();
        var player = e.getPlayer();
        Main.getInstance().getScoreboardManager().updateScoreboard(player);

        if (!eco.hasAccount(player.getUniqueId())) {
            eco.createAccount(player.getUniqueId(), 5000, 0);
            player.sendMessage(Main.prefix + "Willkommen auf SurvivalSMP. Du hast 5000€ Startgeld bekommen!");
            Bukkit.broadcastMessage(Main.prefix + player.getName() + "ist das erste mal auf dem Server!");

        }

    }

}
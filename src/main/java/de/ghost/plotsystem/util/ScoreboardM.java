package de.ghost.plotsystem.util;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.playtime.PlaytimeManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class ScoreboardM {

    private final Main plugin;

    public ScoreboardM(Main plugin, PlaytimeManager playtimeManager) {
        this.plugin = plugin;
    }

    public void updateScoreboard(Player p) {
        EconomyManager eco = plugin.getEconomyManager();
        org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
        Scoreboard board = manager.getNewScoreboard();

        Objective obj = board.registerNewObjective("eco", "dummy", "§b§lGhostLegends.de");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        double money = eco.getMoney(p.getUniqueId());
        double bank = eco.getBank(p.getUniqueId());

        long totalSeconds = Main.getInstance().getPlaytimeManager().getPlaytime(p.getUniqueId());
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        String formatted = String.format("%02d:%02d", hours, minutes);

        obj.getScore("§7").setScore(10);
        obj.getScore("§7§m------------------").setScore(9);
        obj.getScore("§bSpieler: §7" + p.getName()).setScore(8);
        obj.getScore("§7§m------------------").setScore(7);
        obj.getScore("§bBargeld: §7" + (int) money + "€").setScore(6);
        obj.getScore("§bBank: §7" + (int) bank + "€").setScore(5);
        obj.getScore("§bSpielzeit: §7" + formatted).setScore(4);
        obj.getScore("§7").setScore(3);
        obj.getScore("§7§m------------------").setScore(2);
        obj.getScore("§7www.ghostlegends.de").setScore(1);
        obj.getScore("§7§m------------------").setScore(0);

        p.setScoreboard(board);
    }

}

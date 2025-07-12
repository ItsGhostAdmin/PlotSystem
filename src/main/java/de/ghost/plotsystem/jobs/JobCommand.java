package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class JobCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player player)) return false;
        if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
            GUIManager.openJobGUI(player);
            return true;
        } else if (args[0].equalsIgnoreCase("info")) {
            var jp = JobManager.get(player.getUniqueId());
            if (jp.getJob() == null) {
                player.sendMessage(Main.jobs + "Du hast keinen Job.");
            } else {
                player.sendMessage("§7Job: §b" + jp.getJob());
                player.sendMessage("§7Level: §b" + jp.getLevel());
                player.sendMessage("§7XP: §b" + jp.getXP() + "§7/§b" + jp.getXpToNextLevel());
            }
            return true;
        }
        return false;
    }
}
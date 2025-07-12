package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.UUID;

public class JobListener implements Listener {
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        JobPlayer jp = JobManager.get(player.getUniqueId());

        if (jp.getJob() == JobType.MINER) {
            // XP hinzufügen
            jp.addXP(JobType.MINER.getXpPerAction(), player.getUniqueId());

            // Geld berechnen (z. B. über Vault-API)
            int money = jp.getMoneyRewardPerAction();
            reward(player.getUniqueId(), money);

            // ActionBar Feedback
            player.sendActionBar("§7+ " + JobType.MINER.getXpPerAction() + " XP §7| §b+" + money + " §7Money");
        }
    }

    @EventHandler
    public void onEntityKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        UUID uuid = killer.getUniqueId();
        JobPlayer jp = JobManager.get(uuid);
        int money = jp.getMoneyRewardPerAction();

        if (jp.getJob() == JobType.HUNTER) {
            jp.addXP(jp.getJob().getXpPerAction(), uuid); // XP + Geld
            Main.getInstance().getEconomyManager().addMoney(killer.getUniqueId(), 10.0);
            killer.sendActionBar("§7+ " + JobType.HUNTER.getXpPerAction() + " XP §7| §b+" + money + " §7Money");
        }
    }

    public void reward(UUID uuid, double money) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            Main.getInstance().getEconomyManager().addMoney(player.getUniqueId(), money);
        }
    }
}
package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.EnumSet;
import java.util.Set;

public class HolzListener implements Listener {

    private static final Set<Material> LOG_TYPES = EnumSet.of(
            Material.OAK_LOG,
            Material.BIRCH_LOG,
            Material.SPRUCE_LOG,
            Material.JUNGLE_LOG,
            Material.DARK_OAK_LOG,
            Material.ACACIA_LOG,
            Material.MANGROVE_LOG,
            Material.CHERRY_LOG,
            Material.CRIMSON_STEM,
            Material.WARPED_STEM
    );

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        var player = e.getPlayer();
        var block = e.getBlock().getType();
        if (!LOG_TYPES.contains(block)) return;
        var jobPlayer = JobManager.get(player.getUniqueId());
        int money = jobPlayer.getMoneyRewardPerAction();
        if (jobPlayer.getJob() == JobType.HOLZFÄLLER) {
            jobPlayer.addXP(JobType.HOLZFÄLLER.getXpPerAction(), player.getUniqueId());
            Main.getInstance().getEconomyManager().addMoney(player.getUniqueId(), money);
            player.sendActionBar("§7+ " + JobType.HOLZFÄLLER.getXpPerAction() + " XP §7| §b+" + money + " §7Money");
        }
    }

}

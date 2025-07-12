package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.EnumSet;
import java.util.Set;

public class FarmerListener implements Listener {

    // Materialien, die ein Farmer abbauen kann (z.B. Weizen, Karotten, Kartoffeln)
    private static final Set<Material> FARM_MATERIALS = EnumSet.of(
            Material.WHEAT,
            Material.CARROTS,
            Material.POTATOES,
            Material.BEETROOTS,
            Material.SUGAR_CANE,
            Material.MELON,
            Material.PUMPKIN
    );

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        var player = event.getPlayer();
        var blockType = event.getBlock().getType();

        if (!FARM_MATERIALS.contains(blockType)) return;

        var jobPlayer = JobManager.get(player.getUniqueId());

        if (jobPlayer.getJob() == JobType.FARMER) {
            int money = jobPlayer.getMoneyRewardPerAction();
            jobPlayer.addXP(JobType.FARMER.getXpPerAction(), player.getUniqueId());
            Main.getInstance().getEconomyManager().addMoney(player.getUniqueId(), money);
            player.sendActionBar("§7+ " + JobType.FARMER.getXpPerAction() + " XP §7| §b+" + money + " §7Money");
        }
    }
}
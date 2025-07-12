package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

public class GUILIstener implements Listener {

    @EventHandler
    public void onJobGUIClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equalsIgnoreCase("§7Wähle deinen Job")) {
            event.setCancelled(true); // Keine Items rausnehmen

            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;
            if (event.getSlotType() != InventoryType.SlotType.CONTAINER) return;

            Player player = (Player) event.getWhoClicked();
            ItemStack clicked = event.getCurrentItem();

            String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            JobType chosenJob = null;

            for (JobType job : JobType.values()) {
                if (job.getDisplayName().equalsIgnoreCase(name)) {
                    chosenJob = job;
                    break;
                }
            }

            if (chosenJob != null) {
                JobManager.setJob(player.getUniqueId(), chosenJob);
                player.sendMessage(Main.jobs + "Du hast den Job §b" + chosenJob.name() + " §7gewählt!");
                JobManager.setJob(player.getUniqueId(), chosenJob);
                player.closeInventory();
            } else {
                player.sendMessage(Main.jobs + "Unbekannter Job ausgewählt.");
            }
        }
    }
}
package de.ghost.plotsystem.jobs;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class GUIManager {

    public static void openJobGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 9, "§7Wähle deinen Job");

        for (JobType job : JobType.values()) {
            // Benutze das im Enum definierte Icon
            ItemStack item = new ItemStack(job.getIcon());
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName("§b" + job.getDisplayName());
            meta.setLore(List.of(
                    "§7Job: §b" + job.name(),
                    "§7XP pro Aktion: §b" + job.getXpPerAction()
            ));
            item.setItemMeta(meta);

            inv.addItem(item);
        }

        player.openInventory(inv);
    }

}

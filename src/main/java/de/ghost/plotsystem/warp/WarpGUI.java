package de.ghost.plotsystem.warp;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WarpGUI implements Listener {

    private final WarpManager warpManager;

    public WarpGUI(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    public static Inventory createWarpGUI(WarpManager warpManager) {
        Inventory inv = Bukkit.createInventory(null, 27, "§7>>>§cWarps-GUI§7<<<");
        for (String warp : warpManager.getWarps()) {
            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName("§b" + warp);
            item.setItemMeta(meta);
            inv.addItem(item);
        }
        return inv;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle().equals("§7>>>§cWarps-GUI§7<<<")) {
            e.setCancelled(true);
            if (e.getCurrentItem() != null) {
                Player p = (Player) e.getWhoClicked();
                Location loc = warpManager.getWarp(e.getCurrentItem().getItemMeta().getDisplayName().substring(2));
                if (loc != null) {
                    p.teleport(loc);
                }
            }
        }
    }

}

package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HomesGUI implements Listener {

    private final String title;

    public HomesGUI() {
        FileConfiguration cfg = Main.getInstance().getHomesConfig();
        String t = cfg.getString("gui.title", "&aDeine Homes");
        this.title = ChatColor.translateAlternateColorCodes('&', t);
    }

    public void open(Player p) {
        HomeDAO dao = Main.getInstance().getHomeDAO();
        List<Home> homes;
        try {
            homes = dao.getHomes(p.getUniqueId().toString());
        } catch (SQLException e) {
            p.sendMessage(ChatColor.RED + "Fehler beim Laden deiner Homes.");
            return;
        }

        int size = Math.max(9, ((homes.size() - 1) / 9 + 1) * 9);
        Inventory inv = Bukkit.createInventory(p, size, title);

        for (int i = 0; i < homes.size() && i < size; i++) {
            Home h = homes.get(i);
            ItemStack item = new ItemStack(Material.RED_BED);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + h.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + h.getWorld());
            lore.add(ChatColor.GRAY + String.format("x: %.1f y: %.1f z: %.1f", h.getX(), h.getY(), h.getZ()));
            lore.add(ChatColor.YELLOW + "Linksklick: Teleportieren");
            lore.add(ChatColor.RED + "Shift-Rechtsklick: Löschen");
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(i, item);
        }

        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        if (e.getClickedInventory() == null) return;
        if (!e.getView().getTitle().equals(title)) return;

        e.setCancelled(true);
        Player p = (Player) e.getWhoClicked();
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;

        String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        HomeDAO dao = Main.getInstance().getHomeDAO();

        if (e.getClick() == ClickType.SHIFT_RIGHT) {
            // delete
            try {
                boolean ok = dao.deleteHome(p.getUniqueId().toString(), name.toLowerCase());
                if (ok) {
                    p.sendMessage(ChatColor.RED + "Home '" + name + "' gelöscht.");
                    Bukkit.getScheduler().runTask(Main.getInstance(), () -> open(p));
                } else {
                    p.sendMessage(ChatColor.RED + "Home nicht gefunden.");
                }
            } catch (SQLException ex) {
                p.sendMessage(ChatColor.RED + "Fehler beim Löschen.");
            }
            return;
        }

        // teleport
        try {
            Home h = dao.getHome(p.getUniqueId().toString(), name.toLowerCase());
            if (h == null) {
                p.sendMessage(ChatColor.RED + "Home nicht gefunden.");
                return;
            }
            if (h.toLocation() == null) {
                p.sendMessage(ChatColor.RED + "Welt nicht geladen.");
                return;
            }
            p.teleport(h.toLocation());
            p.sendMessage(ChatColor.GREEN + "Teleportiert zu '" + name + "'.");
            p.closeInventory();
        } catch (Exception ex) {
            p.sendMessage(ChatColor.RED + "Fehler beim Teleportieren.");
        }
    }
}
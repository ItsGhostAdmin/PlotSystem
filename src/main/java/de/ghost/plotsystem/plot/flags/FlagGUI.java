package de.ghost.plotsystem.plot.flags;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FlagGUI {

    private static final String TITLE = "§8Plot-Flags";

    public static void open(Player player, PlotManager plotManager, PlotFlagManager flagManager) {
        String plotId = Plot.getPlotId(player.getLocation().getBlockX(), player.getLocation().getBlockZ());

        if (!plotManager.canManageSingle(player, plotId)) {
            player.sendMessage(Main.prefix + "§cDu bist nicht berechtigt, Flags hier zu ändern.");
            return;
        }

        Inventory inv = Bukkit.createInventory(null, 9 * 3, TITLE);

        int slot = 0;
        for (Map.Entry<String, Boolean> entry : flagManager.getAllFlags(plotId).entrySet()) {
            String flag = entry.getKey();
            boolean value = entry.getValue();

            // Symbol (z. B. Zombie-Kopf für PvE)
            ItemStack display = getFlagItem(flag);
            inv.setItem(slot, display);

            // Status (rot/grün)
            ItemStack status = new ItemStack(value ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE);
            ItemMeta meta = status.getItemMeta();

            meta.setDisplayName(value ? "§aAktiviert" : "§cDeaktiviert");

// Statt setLocalizedName speichern wir die Flag im Lore
            List<String> lore = new ArrayList<>();
            lore.add("§7Flag: " + flag); // Hier speichern wir, um welches Flag es sich handelt
            meta.setLore(lore);

            status.setItemMeta(meta);

            inv.setItem(slot + 9, status); // eine Reihe darunter
            slot++;
        }

        player.openInventory(inv);
    }

    public static void handleClick(InventoryClickEvent e, PlotManager plotManager, PlotFlagManager flagManager) {
        if (!e.getView().getTitle().equalsIgnoreCase(TITLE)) return;
        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player)) return;

        String plotId = Plot.getPlotId(player.getLocation().getBlockX(), player.getLocation().getBlockZ());
        if (!plotManager.canManageSingle(player, plotId)) return;

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        ItemMeta meta = clicked.getItemMeta();
        if (!meta.hasLore()) return;

        List<String> lore = meta.getLore();
        if (lore == null || lore.isEmpty()) return;

        String firstLine = lore.get(0);
        if (!firstLine.startsWith("§7Flag: ")) return;

        String flagKey = firstLine.substring("§7Flag: ".length());

        // Toggle Flag
        flagManager.toggleFlag(plotId, flagKey);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
        player.closeInventory();

        // Re-open GUI 1 Tick später
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
                FlagGUI.open(player, plotManager, flagManager), 2L);
    }

    private static ItemStack getFlagItem(String key) {
        ItemStack item;
        String name;

        switch (key.toLowerCase()) {
            case "pve" -> {
                item = new ItemStack(Material.ZOMBIE_HEAD);
                name = "§aPvE (Monster angreifen)";
            }
            case "build" -> {
                item = new ItemStack(Material.BRICKS);
                name = "§aBauen erlaubt";
            }
            case "interact" -> {
                item = new ItemStack(Material.CHEST);
                name = "§aInteraktion erlaubt";
            }
            case "pvp" -> {
                item = new ItemStack(Material.DIAMOND_SWORD);
                name = "§aPvP";
            }
            default -> {
                item = new ItemStack(Material.BARRIER);
                name = "§cUnbekannte Flag: " + key;
            }
        }

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

}

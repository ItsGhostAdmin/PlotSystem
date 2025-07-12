package de.ghost.plotsystem.listener;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.flags.FlagGUI;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GUIClick implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        FlagGUI.handleClick(e, Main.getInstance().getPlotManager(), Main.getInstance().getFlagManager());

        ItemStack clicked = e.getCurrentItem();
        if (clicked != null && clicked.hasItemMeta() && clicked.getItemMeta().hasLore()) {
            List<String> lore = clicked.getItemMeta().getLore();
            if (lore != null && !lore.isEmpty()) {
                String line = lore.get(0); // erste Zeile
                if (line.startsWith("§7Flag: ")) {
                    String flag = line.substring("§7Flag: ".length());
                    // Jetzt kannst du mit dem Flag arbeiten (z.B. toggeln)
                }
            }
        }

    }

}

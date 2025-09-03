package de.ghost.plotsystem.listener;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.util.VanishManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public class JoinListener implements Listener {

    private final EconomyManager economyManager;
    private final VanishManager vanishManager;

    public JoinListener(EconomyManager economyManager, VanishManager vanishManager) {
        this.economyManager = economyManager;
        this.vanishManager = vanishManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        e.setJoinMessage(null);
        if (p.hasPermission("vanish.join")) {
            vanishManager.vanish(p);
        }


        if (!economyManager.hasAccount(p.getUniqueId())) {
            economyManager.createAccount(p.getUniqueId(), 5000, 0);
        }

        if (!p.hasPlayedBefore()) {
            p.getInventory().addItem(ItemStack.of(Material.IRON_HELMET));
            p.getInventory().addItem(ItemStack.of(Material.IRON_CHESTPLATE));
            p.getInventory().addItem(ItemStack.of(Material.IRON_LEGGINGS));
            p.getInventory().addItem(ItemStack.of(Material.IRON_BOOTS));
            p.getInventory().addItem(ItemStack.of(Material.IRON_SWORD));
            p.getInventory().addItem(ItemStack.of(Material.DIAMOND_PICKAXE));
            p.getInventory().addItem(ItemStack.of(Material.COOKED_BEEF, 32));
        }

    }

}

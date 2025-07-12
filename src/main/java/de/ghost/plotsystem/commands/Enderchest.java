package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.util.ReadonlyInventoryTracker;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public class Enderchest implements CommandExecutor, Listener {

    // Wird registriert im Plugin Enable (wichtig)
    // Bukkit.getPluginManager().registerEvents(new ECCommand(), plugin);

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl benutzen.");
            return true;
        }

        if (args.length == 0) {
            // Eigene Enderchest öffnen (volle Rechte)
            player.openInventory(player.getEnderChest());
            player.sendMessage("§aDein Enderchest wurde geöffnet.");
            return true;
        }

        if (args.length == 1) {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target == null || !target.isOnline()) {
                player.sendMessage("§cDer Spieler ist nicht online.");
                return true;
            }

            if (target.equals(player)) {
                // Wenn der Spieler sein eigenes Enderchest mit /ec <eigenen Namen> öffnen will
                player.openInventory(player.getEnderChest());
                player.sendMessage("§aDein Enderchest wurde geöffnet.");
                return true;
            }

            // Andere Spieler Enderchest öffnen — readonly, außer hat Permission
            Inventory targetEC = target.getEnderChest();

            // Neues Inventory klonen, um editierbarkeit zu steuern
            Inventory readonlyInventory = Bukkit.createInventory(player, targetEC.getSize(), target.getName() + "§7's Enderchest");

            // Items kopieren
            readonlyInventory.setContents(targetEC.getContents());

            // Öffne das readonly Inventar
            player.openInventory(readonlyInventory);
            player.sendMessage("§aDu schaust dir das Enderchest von §e" + target.getName() + " §aan.");

            // Speichere im PlayerMetadata, dass dieser Spieler readonly guckt
            ReadonlyInventoryTracker.setReadonly(player, target);

            return true;
        }

        player.sendMessage("§cVerwendung: /ec [Spieler]");
        return true;

    }


    // --- Event um Änderungen an fremden Enderchests zu verhindern, wenn keine Permission ---

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity human = event.getWhoClicked();
        if (!(human instanceof Player player)) return;

        // Prüfe ob Player gerade in readonly Inventory guckt
        if (ReadonlyInventoryTracker.isReadonly(player)) {
            // Falls keine Permission "system.ec.modify", dann klick abbrechen
            if (!player.hasPermission("system.ec.modify")) {
                event.setCancelled(true);
                player.sendMessage("§cDu darfst das Enderchest von anderen nicht bearbeiten!");
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        if (ReadonlyInventoryTracker.isReadonly(p)) {
            ReadonlyInventoryTracker.removeReadonly(p);
        }
    }

}
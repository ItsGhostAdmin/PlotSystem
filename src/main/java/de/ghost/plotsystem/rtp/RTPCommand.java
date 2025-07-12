package de.ghost.plotsystem.rtp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class RTPCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return false;

        Inventory gui = Bukkit.createInventory(null, 9, "§aWähle eine Welt:");
        gui.setItem(2, RTPUtil.createItem(Material.GRASS_BLOCK, "§aOberwelt"));
        gui.setItem(4, RTPUtil.createItem(Material.NETHERRACK, "§cNether"));
        gui.setItem(6, RTPUtil.createItem(Material.END_STONE, "§dEnd"));

        player.openInventory(gui);
        return true;
    }
}
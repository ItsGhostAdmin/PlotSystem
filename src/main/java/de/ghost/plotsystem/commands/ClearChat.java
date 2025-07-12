package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class ClearChat implements CommandExecutor {

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long cooldownTime = 10 * 60 * 1000; // 10 Minuten in Millisekunden

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Dieser Befehl kann nur von Spielern ausgeführt werden.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("clearchat.clear")) {
            player.sendMessage(Main.prefix + "Du hast keine Berechtigung dafür.");
            return true;
        }

        // Bypass für Admins
        if (!player.hasPermission("clearchat.bypasscooldown")) {
            if (player.hasPermission("clearchat.cooldown")) {
                UUID uuid = player.getUniqueId();
                long current = System.currentTimeMillis();

                if (cooldowns.containsKey(uuid)) {
                    long lastUsed = cooldowns.get(uuid);
                    long remaining = cooldownTime - (current - lastUsed);
                    if (remaining > 0) {
                        long seconds = remaining / 1000;
                        long minutes = seconds / 60;
                        seconds %= 60;
                        player.sendMessage(Main.prefix + "§cDu musst noch §7" + minutes + "m " + seconds + "s §cwarten.");
                        return true;
                    }
                }

                cooldowns.put(uuid, current);
            }
        }

        // Clear Chat für alle Spieler
        for (Player p : Bukkit.getOnlinePlayers()) {
            for (int i = 0; i < 100; i++) {
                p.sendMessage(" ");
            }
        }

        Bukkit.broadcastMessage("-----------------------------------------");
        Bukkit.broadcastMessage("§7[§bClearChat§7] §b" + player.getName() + " §7hat den Chat geleert.");
        Bukkit.broadcastMessage("-----------------------------------------");
        return true;
    }
}
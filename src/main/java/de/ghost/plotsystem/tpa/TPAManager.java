package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

public class TPAManager {

    private static final HashMap<UUID, UUID> tpaRequest = new HashMap<>();
    private static final HashMap<UUID, Long> requestTime = new HashMap<>();
    private static final int TIMEOUT = 120000;

    public static void sendTPARequest(Player p, Player target, boolean here) {
        tpaRequest.put(target.getUniqueId(), p.getUniqueId());
        requestTime.put(target.getUniqueId(), System.currentTimeMillis());

        String type = here ? "§e/tpahere" : "§e/tpa";
        p.sendMessage("Du hast eine Teleport-Anfrage an §c" + target.getName() + " §4gesendet!");
        target.sendMessage(p.getName() + " §4möchte sich zu dir teleportieren. §7benutze /tpaccept zum annehmen oder /tpadeny um abzulehnen");

        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            if (tpaRequest.containsKey(target.getUniqueId())&& tpaRequest.get(target.getUniqueId()).equals(p.getUniqueId())) {
                tpaRequest.remove(target.getUniqueId());
                requestTime.remove(target.getUniqueId());
                p.sendMessage("Deine Teleport-Anfrage an §c" + target.getName() + " §4ist abgelaufen!");
                target.sendMessage("Die Teleport-Anfrage von §c" + p.getName() + " §4ist abgelaufen!");
            }
        }, 20L * 120);
    }

    public static void acceptTPARequest(Player target) {
        if (!tpaRequest.containsKey(target.getUniqueId())) {
            target.sendMessage("Du hast keine Teleportations-Anfragen");
            return;
        }
        UUID senderUUID = tpaRequest.get(target.getUniqueId());
        Player p = Bukkit.getPlayer(senderUUID);
        if (p == null || !p.isOnline()) {
            target.sendMessage("Der Spieler ist nicht mehr Online!");
            tpaRequest.remove(target.getUniqueId());
            return;
        }
        long requestTimes = requestTime.getOrDefault(target.getUniqueId(), 0L);
        if (System.currentTimeMillis() - requestTimes > TIMEOUT) {
            target.sendMessage("Die Teleportations-Anfrage ist bereits abgelaufen!");
            tpaRequest.remove(target.getUniqueId());
            requestTime.remove(target.getUniqueId());
            return;
        }
        p.teleport(target.getLocation());
        p.sendMessage("Teleportations-Anfrage angenommen! Du wirst zu §c" + target.getName() + " §4teleportiert");
        target.sendMessage("Du hast die Teleportations-Anfrage von §c" + p.getName() + " §4angenommen");
        requestTime.remove(target.getUniqueId());
        tpaRequest.remove(target.getUniqueId());
    }

    public static void denyTPARequest(Player target) {
        if (!tpaRequest.containsKey(target.getUniqueId())) {
            target.sendMessage("Du hast keine Teleportations-Anfragen");
            return;
        }
        UUID senderUUID = tpaRequest.get(target.getUniqueId());
        Player p = Bukkit.getPlayer(senderUUID);

        if (p != null && p.isOnline()) {
            p.sendMessage("Deine Teleportations-Anfrage an §c" + target.getName() + " §4wurde abgelehnt");
            target.sendMessage("Du hast die Teleportations-Anfrage von §c" + p.getName() + " §4abgelehnt!");
            tpaRequest.remove(target.getUniqueId());
            requestTime.remove(target.getUniqueId());
        }
    }

}

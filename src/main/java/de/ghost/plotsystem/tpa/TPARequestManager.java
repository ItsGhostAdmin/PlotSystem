package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class TPARequestManager {

    private final Main plugin;

    // Map: Empfänger -> Sender
    private final Map<Player, Player> pendingRequests = new HashMap<>();

    public TPARequestManager(Main plugin) {
        this.plugin = plugin;
    }

    public void addRequest(Player sender, Player receiver) {
        pendingRequests.put(receiver, sender);
    }

    public Player getSender(Player receiver) {
        return pendingRequests.get(receiver);
    }

    public boolean hasRequest(Player receiver) {
        return pendingRequests.containsKey(receiver);
    }

    public void removeRequest(Player receiver) {
        pendingRequests.remove(receiver);
    }

    public boolean isSender(Player sender, Player receiver) {
        return pendingRequests.get(receiver) != null && pendingRequests.get(receiver).equals(sender);
    }

    public boolean removeRequestsBySender(Player sender) {
        boolean removed = false;
        // Iterator über die Einträge, um sicher zu entfernen
        Iterator<Map.Entry<Player, Player>> iterator = pendingRequests.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Player, Player> entry = iterator.next();
            if (entry.getValue().equals(sender)) {
                Player receiver = entry.getKey();
                receiver.sendMessage(Main.tpa + sender.getName() + " hat seine Teleportanfrage abgebrochen.");
                iterator.remove();
                removed = true;
            }
        }
        return removed;
    }

}

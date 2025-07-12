package de.ghost.plotsystem.util;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class ReadonlyInventoryTracker {

    // Spieler, die gerade fremde Enderchests readonly ansehen
    private static final Set<Player> readonlyViewers = new HashSet<>();

    // Merke, dass Spieler im readonly Modus ist
    public static void setReadonly(Player player, Player target) {
        readonlyViewers.add(player);
    }

    // Entferne aus readonly Modus (optional, wenn du Listener für InventoryClose hast)
    public static void removeReadonly(Player player) {
        readonlyViewers.remove(player);
    }

    // Prüfe ob Spieler readonly guckt
    public static boolean isReadonly(Player player) {
        return readonlyViewers.contains(player);
    }

}

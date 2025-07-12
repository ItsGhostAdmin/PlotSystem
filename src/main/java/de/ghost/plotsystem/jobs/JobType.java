package de.ghost.plotsystem.jobs;

import org.bukkit.Material;

public enum JobType {
    MINER("Miner", 10, Material.IRON_PICKAXE),
    FARMER("Farmer", 8, Material.WHEAT),
    HUNTER("Jäger", 12, Material.BOW),
    HOLZFÄLLER("Baumfäller", 20, Material.IRON_AXE);

    private final String displayName;
    private final int xpPerAction;
    private final Material icon;

    JobType(String displayName, int xpPerAction, Material icon) {
        this.displayName = displayName;
        this.xpPerAction = xpPerAction;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getXpPerAction() {
        return xpPerAction;
    }

    public Material getIcon() {
        return icon;
    }
}

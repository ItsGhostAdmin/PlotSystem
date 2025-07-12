package de.ghost.plotsystem.chestshop;

import org.bukkit.block.Block;

import java.util.UUID;

public class ShopData {

    private final Block sign;
    private final Block chest;
    private final UUID owner;

    public ShopData(Block sign, Block chest, UUID owner) {
        this.sign = sign;
        this.chest = chest;
        this.owner = owner;
    }

    public Block getSign() {
        return sign;
    }

    public Block getChest() {
        return chest;
    }

    public UUID getOwner() {
        return owner;
    }

}

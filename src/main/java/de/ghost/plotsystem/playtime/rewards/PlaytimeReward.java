package de.ghost.plotsystem.playtime.rewards;

import org.bukkit.entity.Player;

import java.util.function.Consumer;

public class PlaytimeReward {

    private final long requiredseconds;
    private final String id;
    private final Consumer<Player> rewardAcion;

    public PlaytimeReward(String id, long requiredseconds, Consumer<Player> rewardAcion) {
        this.id = id;
        this.requiredseconds = requiredseconds;
        this.rewardAcion = rewardAcion;
    }

    public Consumer<Player> getRewardAcion() {
        return rewardAcion;
    }

    public long getRequiredseconds() {
        return requiredseconds;
    }

    public String getId() {
        return id;
    }

    public void giveReward(Player player) {
        rewardAcion.accept(player);
    }

}

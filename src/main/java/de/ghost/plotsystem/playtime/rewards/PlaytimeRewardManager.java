package de.ghost.plotsystem.playtime.rewards;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.playtime.PlaytimeManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlaytimeRewardManager {

    private final PlaytimeManager playtimeManager;
    private final List<PlaytimeReward> rewards = new ArrayList<>();
    private final EconomyManager economyManager;

    public PlaytimeRewardManager(PlaytimeManager playtimeManager, EconomyManager economyManager) {
        this.playtimeManager = playtimeManager;
        this.economyManager = economyManager;

        // Beispiel-Belohnungen:
        rewards.add(new PlaytimeReward("reward_1h", 3600, player -> {
            player.sendMessage(Main.belohnung + "Du hast 1 Stunde gespielt!");
            economyManager.addMoney(player.getUniqueId(), 1000);
        }));

        rewards.add(new PlaytimeReward("reward_5h", 5 * 3600, player -> {
            player.sendMessage(Main.belohnung + "Du hast 5 Stunden gespielt!");
            economyManager.addMoney(player.getUniqueId(), 5000);
        }));

        rewards.add(new PlaytimeReward("reward_10h", 10 * 3600, player -> {
            player.sendMessage(Main.belohnung + "10 Stunden erreicht!");
            economyManager.addMoney(player.getUniqueId(), 20000);
        }));

        rewards.add(new PlaytimeReward("reward_20h", 10 * 3600, player -> {
            player.sendMessage(Main.belohnung + "20 Stunden erreicht!");
            economyManager.addMoney(player.getUniqueId(), 30000);
        }));

        rewards.add(new PlaytimeReward("reward_30h", 10 * 3600, player -> {
            player.sendMessage(Main.belohnung + "30 Stunden erreicht!");
            economyManager.addMoney(player.getUniqueId(), 40000);
        }));

        rewards.add(new PlaytimeReward("reward_40h", 10 * 3600, player -> {
            player.sendMessage(Main.belohnung + "40 Stunden erreicht!");
            economyManager.addMoney(player.getUniqueId(), 70000);
        }));

        rewards.add(new PlaytimeReward(Main.belohnung + "reward_50h", 10 * 3600, player -> {
            player.sendMessage(Main.belohnung + "50 Stunden erreicht!");
            economyManager.addMoney(player.getUniqueId(), 100000);
        }));
    }

    public void check(Player player) {
        long playtime = playtimeManager.getPlaytime(player.getUniqueId());

        for (PlaytimeReward reward : rewards) {
            if (playtime >= reward.getRequiredseconds() && !hasReceived(player.getUniqueId(), reward)) {
                reward.giveReward(player);
                markReceived(player.getUniqueId(), reward);
            }
        }
    }

    private boolean hasReceived(UUID uuid, PlaytimeReward reward) {
        try {
            PreparedStatement ps = playtimeManager.getDb().getConnection().prepareStatement(
                    "SELECT 1 FROM playtime_rewards WHERE uuid = ? AND reward_id = ?");
            ps.setString(1, uuid.toString());
            ps.setString(2, reward.getId());
            ResultSet rs = ps.executeQuery();
            boolean received = rs.next();
            rs.close();
            ps.close();
            return received;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    private void markReceived(UUID uuid, PlaytimeReward reward) {
        try {
            PreparedStatement ps = playtimeManager.getDb().getConnection().prepareStatement(
                    "INSERT INTO playtime_rewards (uuid, reward_id) VALUES (?, ?)");
            ps.setString(1, uuid.toString());
            ps.setString(2, reward.getId());
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

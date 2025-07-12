package de.ghost.plotsystem.jobs;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class JobPlayer {

    private JobType activeJob;

    // Fortschritt pro Job (Job → Level & XP)
    private Map<JobType, JobProgress> jobData = new EnumMap<>(JobType.class);

    public JobPlayer() {
        this.jobData = new EnumMap<>(JobType.class);
        if (activeJob != null) {
            this.jobData.put(activeJob, new JobProgress(1, 0));
        }
    }

    public JobType getJob() {
        return activeJob;
    }

    public void setJob(JobType job) {
        this.activeJob = job;
        jobData.putIfAbsent(job, new JobProgress(1, 0));
    }

    public int getLevel() {
        jobData.putIfAbsent(activeJob, new JobProgress(1, 0)); // 🔐 Sicherheit!
        return jobData.get(activeJob).level;
    }

    public int getXP() {
        jobData.putIfAbsent(activeJob, new JobProgress(1, 0));
        return jobData.get(activeJob).xp;
    }


    public int getXpToNextLevel() {
        return getLevel() * 100;
    }

    public void addXP(int amount, UUID uuid) {
        jobData.putIfAbsent(activeJob, new JobProgress(1, 0));
        var progress = jobData.get(activeJob);
        progress.xp += amount;

        while (progress.xp >= xpNeededForNextLevel(progress.level)) {
            progress.xp -= xpNeededForNextLevel(progress.level);
            progress.level++;

            // Jetzt funktioniert das:
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.sendMessage(Main.jobs + "Job-Level Up! Du bist jetzt Level §b" + progress.level);
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
            }
        }
    }

    public int getMoneyRewardPerAction() {
        var progress = jobData.getOrDefault(activeJob, new JobProgress(1, 0));
        return progress.level; // Level = Geld pro Aktion
    }

    private int xpNeededForNextLevel(int level) {
        return level * 100;
    }

    // Für Speicher/Lesen aus JSON
    public Map<JobType, JobProgress> getAllProgress() {
        return jobData;
    }

    public static class JobProgress {
        public int level;
        public int xp;

        public JobProgress(int level, int xp) {
            this.level = level;
            this.xp = xp;
        }

        public JobProgress() {} // Für Gson
    }

}

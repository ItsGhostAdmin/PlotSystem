package de.ghost.plotsystem.main;

import de.ghost.plotsystem.chestshop.ChestShopManager;
import de.ghost.plotsystem.chestshop.ShopListener;
import de.ghost.plotsystem.commands.*;
import de.ghost.plotsystem.economy.*;
import de.ghost.plotsystem.homesystem.DelHomeCommand;
import de.ghost.plotsystem.homesystem.HomeCommand;
import de.ghost.plotsystem.homesystem.HomeManager;
import de.ghost.plotsystem.homesystem.SetHomeCommand;
import de.ghost.plotsystem.jobs.*;
import de.ghost.plotsystem.listener.*;
import de.ghost.plotsystem.playtime.PlaytimeCommand;
import de.ghost.plotsystem.playtime.PlaytimeDatabase;
import de.ghost.plotsystem.playtime.PlaytimeManager;
import de.ghost.plotsystem.playtime.rewards.PlaytimeRewardManager;
import de.ghost.plotsystem.plot.flags.PVEListener;
import de.ghost.plotsystem.plot.flags.PlotFlagManager;
import de.ghost.plotsystem.plot.PlotManager;
import de.ghost.plotsystem.rtp.RTPCommand;
import de.ghost.plotsystem.rtp.RTPGUIListener;
import de.ghost.plotsystem.tpa.TPA;
import de.ghost.plotsystem.tpa.TPADeny;
import de.ghost.plotsystem.tpa.TPAHere;
import de.ghost.plotsystem.tpa.TPAccept;
import de.ghost.plotsystem.util.*;
import de.ghost.plotsystem.warp.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;

public class Main extends JavaPlugin {

    private static Main instance;


    public static String prefix = "§7[§bCityBuild§7] §7";
    public static String belohnung = "§7[§bBelohnung§7] ";
    public static String jobs = "§7[§bJobs§7] ";

    private PlotManager plotManager;
    private SpawnManager spawnManager;
    private PlotFlagManager flagManager;
    private EconomyManager economyManager;
    private EconomySQLManager economySQLManager;
    private ChestShopManager shopManager;
    private WarpManager warpManager;
    private PlaytimeDatabase playtimeDatabase;
    private PlaytimeManager playtimeManager;
    private ScoreboardM scoreboardManager;
    private VanishManager vanishManager;
    private HomeManager homeManager;
    private PlaytimeRewardManager playtimeRewardManager;

    @Override
    public void onEnable() {
        instance = this;
        plotManager = new PlotManager();
        spawnManager = new SpawnManager();
        flagManager = new PlotFlagManager();
        economySQLManager = new EconomySQLManager();
        economyManager = new EconomyManager(economySQLManager);
        warpManager = new WarpManager(this);
        playtimeDatabase = new PlaytimeDatabase();
        playtimeManager = new PlaytimeManager(playtimeDatabase);
        vanishManager = new VanishManager();
        homeManager = new HomeManager(this);
        playtimeRewardManager = new PlaytimeRewardManager(playtimeManager, economyManager);
        JobManager.init();

        economySQLManager.connect();
        economySQLManager.createTable();
        playtimeDatabase.connect();
        playtimeDatabase.createTable();

        WorldGenerator.generateCityBuildWorld();
        shopManager = new ChestShopManager();
        scoreboardManager = new ScoreboardM(this, playtimeManager);


        registerCommands();
        registerListener();

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    getScoreboardManager().updateScoreboard(player);
                }
            }
        }.runTaskTimer(Main.getInstance(), 0L, 40L); // 100 Ticks = 5 Sekunden


        new BukkitRunnable() {

            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    getPlaytimeManager().updateOnlinePlaytimes();
                }
            }
        }.runTaskTimerAsynchronously(this, 20L, 20L);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                playtimeRewardManager.check(player);
            }
        }, 20L * 60, 20L * 60); // jede Minute
    }


    private void registerCommands() {
        getCommand("createcitybuild").setExecutor(new CreateCityBuildCommand());
        getCommand("p").setExecutor(new PlotCommand(plotManager, this));
        getCommand("tpworld").setExecutor(new TpWorldCommand());
        getCommand("spawn").setExecutor(new SpawnCommand(spawnManager));
        getCommand("eco").setExecutor(new EcoCommand());
        getCommand("bank").setExecutor(new BankCommand());
        getCommand("pay").setExecutor(new PayCommand());
        getCommand("money").setExecutor(new MoneyCommand());
        getCommand("warp").setExecutor(new Warp(warpManager));
        getCommand("setwarp").setExecutor(new SetWarp(warpManager));
        getCommand("delwarp").setExecutor(new DelWarp(warpManager));
        getCommand("tpa").setExecutor(new TPA());
        getCommand("tpaccept").setExecutor(new TPAccept());
        getCommand("tpadeny").setExecutor(new TPADeny());
        getCommand("tpahere").setExecutor(new TPAHere());
        getCommand("playtime").setExecutor(new PlaytimeCommand(playtimeManager));
        getCommand("chatclear").setExecutor(new ClearChat());
        getCommand("v").setExecutor(new Vanish(vanishManager));
        getCommand("vanish").setExecutor(new Vanish(vanishManager));
        getCommand("rtp").setExecutor(new RTPCommand());
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("job").setExecutor(new JobCommand());
        getCommand("ptime").setExecutor(new PTime());
        getCommand("pweather").setExecutor(new PWeather());
        getCommand("ec").setExecutor(new Enderchest());


        getCommand("p").setTabCompleter(new PlotTabcompleter());
        getCommand("eco").setTabCompleter(new EconomyTabCompleter());
        getCommand("bank").setTabCompleter(new EconomyTabCompleter());
        getCommand("ptime").setTabCompleter(new PTime());
        getCommand("pweather").setTabCompleter(new PWeather());
    }

    private void registerListener() {
        getServer().getPluginManager().registerEvents(new PlotProtectionListener(plotManager), this);
        getServer().getPluginManager().registerEvents(new SpawnJoin(spawnManager), this);
        getServer().getPluginManager().registerEvents(new CreatureSpawn(), this);
        getServer().getPluginManager().registerEvents(new GUIClick(), this);
        getServer().getPluginManager().registerEvents(new StreetProtectionListener(plotManager), this);
        getServer().getPluginManager().registerEvents(new PVEListener(plotManager, flagManager), this);
        getServer().getPluginManager().registerEvents(new ShopListener(economyManager, shopManager), this);
        getServer().getPluginManager().registerEvents(new WarpGUI(warpManager), this);
        getServer().getPluginManager().registerEvents(new PlaytimeManager(playtimeDatabase), this);
        getServer().getPluginManager().registerEvents(new ScoreboardJoin(), this);
        getServer().getPluginManager().registerEvents(new DeathListener(spawnManager), this);
        getServer().getPluginManager().registerEvents(new RTPGUIListener(), this);
        getServer().getPluginManager().registerEvents(new JoinListener(economyManager, vanishManager), this);
        getServer().getPluginManager().registerEvents(new QuitListener(), this);
        getServer().getPluginManager().registerEvents(new JobListener(), this);
        getServer().getPluginManager().registerEvents(new GUILIstener(), this);
        getServer().getPluginManager().registerEvents(new HolzListener(), this);
        getServer().getPluginManager().registerEvents(new FarmerListener(), this);
        getServer().getPluginManager().registerEvents(new Enderchest(), this);
    }

    @Override
    public void onDisable() {
        economySQLManager.disconnect();
        playtimeDatabase.disconnect();
        JobManager.saveAll();
    }

    public static Main getInstance() {
        return instance;
    }

    public PlotManager getPlotManager() {
        return plotManager;
    }

    public PlotFlagManager getFlagManager() {
        return flagManager;
    }

    public EconomySQLManager getEconomySQLManager() {
        return economySQLManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public PlaytimeManager getPlaytimeManager() {
        return playtimeManager;
    }

    public PlaytimeDatabase getPlaytimeDatabase() {
        return playtimeDatabase;
    }

    public ScoreboardM getScoreboardManager() {
        return scoreboardManager;
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

}

package com.exemple.playerJobs.storage;

import com.exemple.playerJobs.PlayerJobs;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class JobManager {

    private final PlayerJobs plugin;
    private final File storageFile;
    private YamlConfiguration storage;

    // job definitions loaded from config
    public static final class JobDef {
        public final String id;
        public final String display;
        public final Map<String, Double> xpPerAction; // key -> xp
        public final double baseXp;
        public final double xpMultiplier;
        public final double rewardPerLevel;

        public JobDef(String id, String display, Map<String, Double> xpPerAction,
                      double baseXp, double xpMultiplier, double rewardPerLevel) {
            this.id = id;
            this.display = display;
            this.xpPerAction = xpPerAction;
            this.baseXp = baseXp;
            this.xpMultiplier = xpMultiplier;
            this.rewardPerLevel = rewardPerLevel;
        }

        public double xpToLevel(int level) {
            // level 1 -> baseXp, level 2 -> baseXp * multiplier, level n -> baseXp * multiplier^(n-1)
            return baseXp * Math.pow(xpMultiplier, Math.max(0, level - 1));
        }
    }

    private final Map<String, JobDef> jobDefs = new HashMap<>();

    public JobManager(PlayerJobs plugin) {
        this.plugin = plugin;
        this.storageFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage-file", "players.yml"));
    }

    public void load() {
        // load storage
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        if (!storageFile.exists()) {
            try { storageFile.createNewFile(); } catch (IOException e) { plugin.getLogger().severe("Could not create storage file."); }
        }
        storage = YamlConfiguration.loadConfiguration(storageFile);

        // load job defs from config
        ConfigurationSection jobs = plugin.getConfig().getConfigurationSection("jobs");
        if (jobs != null) {
            for (String key : jobs.getKeys(false)) {
                ConfigurationSection s = jobs.getConfigurationSection(key);
                String display = s.getString("display-name", key);
                Map<String, Double> xpMap = new HashMap<>();
                ConfigurationSection actions = s.getConfigurationSection("xp-per-action");
                if (actions != null) {
                    for (String a : actions.getKeys(false)) {
                        xpMap.put(a.toUpperCase(Locale.ROOT), actions.getDouble(a));
                    }
                }
                double base = s.getDouble("base-xp-to-level", 100.0);
                double mult = s.getDouble("xp-level-multiplier", 1.5);
                double reward = s.getDouble("reward-per-level", 10.0);
                jobDefs.put(key.toLowerCase(Locale.ROOT), new JobDef(key.toLowerCase(Locale.ROOT), display, xpMap, base, mult, reward));
            }
        }
    }

    public void save() {
        try {
            storage.save(storageFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player job data: " + e.getMessage());
        }
    }

    // player data helpers: path players.<uuid>.<job>.xp and .level
    private String pathFor(UUID player, String jobId, String key) {
        return "players." + player.toString() + "." + jobId + "." + key;
    }

    public int getLevel(UUID player, String jobId) {
        return storage.getInt(pathFor(player, jobId, "level"), 1);
    }

    public double getXp(UUID player, String jobId) {
        return storage.getDouble(pathFor(player, jobId, "xp"), 0.0);
    }

    public void addXp(Player player, String jobId, double xp) {
        JobDef def = jobDefs.get(jobId.toLowerCase(Locale.ROOT));
        if (def == null) return;
        UUID pu = player.getUniqueId();
        double currentXp = getXp(pu, jobId);
        int currentLevel = getLevel(pu, jobId);
        currentXp += xp;

        double needed = def.xpToLevel(currentLevel);
        // level up while xp >= needed
        while (currentXp >= needed) {
            currentXp -= needed;
            currentLevel++;
            // reward money using Vault
            double reward = def.rewardPerLevel;
            Economy econ = PlayerJobs.getEconomy();
            if (econ != null) {
                econ.depositPlayer(player, reward);
            }
            // show title if enabled
            if (plugin.getConfig().getBoolean("levelup-show-title", true)) {
                String title = plugin.getConfig().getString("levelup-title", "&aLevel Up!").replace("&", "§");
                String sub = plugin.getConfig().getString("levelup-subtitle", "&eYou reached %job% level %level% and received $%reward%");
                sub = sub.replace("%job%", def.display).replace("%level%", String.valueOf(currentLevel)).replace("%reward%", String.format("%.2f", reward)).replace("&", "§");
                player.sendTitle(title, sub, 10, 60, 10);
            } else {
                player.sendMessage("§aYou leveled up in " + def.display + " to level " + currentLevel + " and earned $" + reward);
            }
            needed = def.xpToLevel(currentLevel);
        }

        // persist
        storage.set(pathFor(pu, jobId, "xp"), currentXp);
        storage.set(pathFor(pu, jobId, "level"), currentLevel);
        save();
    }

    public Map<String, JobDef> getJobDefs() { return Collections.unmodifiableMap(jobDefs); }

    // convenience for GUI: get progress fraction [0..1)
    public double getProgressFraction(UUID player, String jobId) {
        JobDef def = jobDefs.get(jobId.toLowerCase(Locale.ROOT));
        if (def == null) return 0.0;
        int level = getLevel(player, jobId);
        double currentXp = getXp(player, jobId);
        double need = def.xpToLevel(level);
        if (need <= 0) return 0.0;
        return Math.max(0.0, Math.min(1.0, currentXp / need));
    }
}

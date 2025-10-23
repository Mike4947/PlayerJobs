package com.exemple.playerJobs;

import com.exemple.playerJobs.commands.JobCommand;
import com.exemple.playerJobs.listeners.BlockListeners;
import com.exemple.playerJobs.listeners.FishListener;
import com.exemple.playerJobs.storage.JobManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerJobs extends JavaPlugin {

    private static PlayerJobs instance;
    private static Economy econ;
    private JobManager jobManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // setup Vault
        if (!setupEconomy()) {
            getLogger().severe("Vault or an economy provider is required. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // job manager: loads players.yml and config jobs
        jobManager = new JobManager(this);
        jobManager.load();

        // listeners
        getServer().getPluginManager().registerEvents(new BlockListeners(jobManager), this);
        getServer().getPluginManager().registerEvents(new FishListener(jobManager), this);

        // command
        if (getCommand("job") != null) {
            JobCommand jc = new JobCommand(this, jobManager);
            getCommand("job").setExecutor(jc);
            getCommand("job").setTabCompleter(jc);
        }

        getLogger().info("PlayerJobs enabled.");
    }

    @Override
    public void onDisable() {
        if (jobManager != null) jobManager.save();
        getLogger().info("PlayerJobs disabled.");
    }

    public static PlayerJobs getInstance() { return instance; }
    public static Economy getEconomy() { return econ; }
    public JobManager getJobManager() { return jobManager; }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }
}

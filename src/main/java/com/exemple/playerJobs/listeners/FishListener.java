package com.exemple.playerJobs.listeners;

import com.exemple.playerJobs.storage.JobManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

public class FishListener implements Listener {

    private final JobManager manager;

    public FishListener(JobManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getCaught() == null) return;
        if (!(event.getPlayer() instanceof Player)) return;
        Player p = event.getPlayer();
        JobManager.JobDef fishing = manager.getJobDefs().get("fishing");
        if (fishing == null) return;
        // use a simple key "FISHING_FISH" as in config
        Double xp = fishing.xpPerAction.get("FISHING_FISH");
        if (xp != null) manager.addXp(p, "fishing", xp);
    }
}

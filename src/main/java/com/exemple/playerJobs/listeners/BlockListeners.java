package com.exemple.playerJobs.listeners;

import com.exemple.playerJobs.storage.JobManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockListeners implements Listener {

    private final JobManager manager;

    public BlockListeners(JobManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player p = event.getPlayer();
        Block b = event.getBlock();
        Material mat = b.getType();

        // mining job: if mat mapped in jobDefs mining xp map
        JobManager.JobDef mining = manager.getJobDefs().get("mining");
        if (mining != null) {
            Double xp = mining.xpPerAction.get(mat.name());
            if (xp != null) {
                manager.addXp(p, "mining", xp);
            } else {
                // sometimes ore types are named differently; check common ore mapping
            }
        }

        // woodcutting: check logs
        JobManager.JobDef wood = manager.getJobDefs().get("woodcutting");
        if (wood != null) {
            Double wxp = wood.xpPerAction.get(mat.name());
            if (wxp != null) manager.addXp(p, "woodcutting", wxp);
        }

        // farming: if breaking fully grown crops, grant xp (simple heuristic)
        JobManager.JobDef farm = manager.getJobDefs().get("farming");
        if (farm != null) {
            // treat WHEAT, CARROTS, POTATOES as farmables (player breaks them)
            Double fxp = farm.xpPerAction.get(mat.name());
            if (fxp != null) manager.addXp(p, "farming", fxp);
        }
    }
}

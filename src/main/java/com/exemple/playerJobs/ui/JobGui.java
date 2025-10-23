package com.exemple.playerJobs.ui;

import com.exemple.playerJobs.storage.JobManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.UUID;

public class JobGui {

    private final JobManager manager;

    public JobGui(JobManager manager) {
        this.manager = manager;
    }

    public void open(Player p) {
        int jobCount = manager.getJobDefs().size();
        int size = Math.max(9, Math.min(54, ((jobCount - 1) / 9 + 1) * 9));
        Inventory inv = Bukkit.createInventory(null, size, ChatColor.DARK_GREEN + "Player Jobs");

        int slot = 0;
        UUID pu = p.getUniqueId();
        for (JobManager.JobDef def : manager.getJobDefs().values()) {
            int level = manager.getLevel(pu, def.id);
            double progress = manager.getProgressFraction(pu, def.id);
            int percent = (int) Math.round(progress * 100.0);

            ItemStack item = new ItemStack(Material.BOOK);
            ItemMeta m = item.getItemMeta();
            if (m != null) {
                m.setDisplayName(ChatColor.GOLD + def.display);
                m.setLore(List.of(
                        ChatColor.GRAY + "Level: " + level,
                        ChatColor.GRAY + "Progress: " + percent + "%",
                        ChatColor.GRAY + "Next level: " + (int)def.xpToLevel(level) + " XP",
                        ChatColor.GREEN + "Reward: $" + String.format("%.2f", def.rewardPerLevel)
                ));
                item.setItemMeta(m);
            }
            inv.setItem(slot++, item);
        }

        p.openInventory(inv);
    }
}

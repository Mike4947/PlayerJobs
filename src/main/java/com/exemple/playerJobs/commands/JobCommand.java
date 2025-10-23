package com.exemple.playerJobs.commands;

import com.exemple.playerJobs.PlayerJobs;
import com.exemple.playerJobs.storage.JobManager;
import com.exemple.playerJobs.ui.JobGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class JobCommand implements CommandExecutor, org.bukkit.command.TabCompleter {

    private final PlayerJobs plugin;
    private final JobManager manager;

    public JobCommand(PlayerJobs plugin, JobManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    private void sendHelp(CommandSender s) {
        s.sendMessage("§6/ job §7- open jobs GUI (or /job reload)");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("playerjobs.reload")) {
                sender.sendMessage("§cYou don't have permission.");
                return true;
            }
            plugin.reloadConfig();
            manager.load();
            sender.sendMessage("§aPlayerJobs reloaded.");
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can open the jobs GUI.");
            return true;
        }

        Player p = (Player) sender;
        JobGui gui = new JobGui(manager);
        gui.open(p);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) out.add("reload");
        return out;
    }
}

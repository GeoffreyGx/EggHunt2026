package com.geoffreygx.eggHunt2026.Commands;

import com.geoffreygx.eggHunt2026.EggHunt2026;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EggTopCommand implements SubCommand {
    @Override
    public String getName() {
        return "top";
    }

    @Override
    public String getDescription() {
        return "Displays the players who have redeemed the most eggs";
    }

    @Override
    public String getSyntax() {
        return "/egg top";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        List<String[]> top = EggHunt2026.getInstance().getDatabaseManager().getTopPlayers(10);
        
        if (top.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "No eggs have been found yet!");
            return;
        }

        sender.sendMessage(ChatColor.GOLD + "--- EggHunt Leaderboard ---");
        for (int i = 0; i < top.size(); i++) {
            String[] entry = top.get(i);
            UUID uuid = UUID.fromString(entry[0]);
            OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
            String name = player.getName() != null ? player.getName() : "Unknown";
            sender.sendMessage(ChatColor.YELLOW + String.valueOf(i + 1) + ". " + ChatColor.WHITE + name + ": " + ChatColor.AQUA + entry[1] + " eggs");
        }
    }

    @Override
    public List<String> getSubcommandArguments(CommandSender sender, String[] args) {
        return new ArrayList<>();
    }
}

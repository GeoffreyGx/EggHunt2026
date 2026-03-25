package com.geoffreygx.eggHunt2026.Commands;

import com.geoffreygx.eggHunt2026.EggHunt2026;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class EggListCommand implements SubCommand {
    @Override
    public String getName() {
        return "list";
    }

    @Override
    public String getDescription() {
        return "Shows all the eggs you have gathered";
    }

    @Override
    public String getSyntax() {
        return "/egg list";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return;
        }

        List<String[]> eggs = EggHunt2026.getInstance().getDatabaseManager().getPlayerEggs(player.getUniqueId().toString());

        if (eggs.isEmpty()) {
            player.sendMessage(ChatColor.RED + "You haven't found any eggs yet!");
            return;
        }

        player.sendMessage(ChatColor.GOLD + "--- Your Found Eggs ---");
        for (String[] egg : eggs) {
            player.sendMessage(ChatColor.YELLOW + "Skin: " + ChatColor.AQUA + egg[0] + ChatColor.YELLOW + " | Quote: " + ChatColor.WHITE + egg[1]);
        }
    }

    @Override
    public List<String> getSubcommandArguments(CommandSender sender, String[] args) {
        return new ArrayList<>();
    }
}

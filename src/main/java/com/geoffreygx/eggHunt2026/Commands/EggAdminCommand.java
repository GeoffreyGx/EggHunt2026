package com.geoffreygx.eggHunt2026.Commands;

import com.geoffreygx.eggHunt2026.EggHunt2026;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EggAdminCommand implements SubCommand {
    @Override
    public String getName() {
        return "admin";
    }

    @Override
    public String getDescription() {
        return "Admin operations for EggHunt";
    }

    @Override
    public String getSyntax() {
        return "/egg admin <reset_player|reset_eggs|list>";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (!sender.hasPermission("egghunt.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use admin commands!");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: " + getSyntax());
            return;
        }

        String action = args[1].toLowerCase();

        switch (action) {
            case "reset_player":
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.RED + "Usage: /egg admin reset_player <player>");
                    return;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);
                EggHunt2026.getInstance().getDatabaseManager().resetPlayerData(target.getUniqueId().toString());
                sender.sendMessage(ChatColor.GREEN + "Reset all egg data for player: " + target.getName());
                break;

            case "reset_eggs":
                List<String[]> allEggs = EggHunt2026.getInstance().getDatabaseManager().getAllEggs();
                for (String[] entry : allEggs) {
                    Location loc = EggHunt2026.getInstance().getDatabaseManager().stringToLocation(entry[0]);
                    if (loc != null && loc.getWorld() != null) {
                        loc.getBlock().setType(Material.AIR);
                    }
                }
                EggHunt2026.getInstance().getDatabaseManager().clearDatabase();
                sender.sendMessage(ChatColor.GREEN + "All eggs removed from map and database.");
                break;

            case "list":
                List<String[]> activeEggs = EggHunt2026.getInstance().getDatabaseManager().getAllActiveEggs();
                if (activeEggs.isEmpty()) {
                    sender.sendMessage(ChatColor.RED + "No active eggs on the map.");
                    return;
                }
                sender.sendMessage(ChatColor.GOLD + "--- Active Eggs ---");
                for (String[] egg : activeEggs) {
                    String coords = egg[0];
                    String owner = egg[1];
                    String quoteSnippet = egg[2].length() > 20 ? egg[2].substring(0, 20) + "..." : egg[2];
                    
                    TextComponent message = new TextComponent(ChatColor.YELLOW + "Skin: " + ChatColor.AQUA + owner + 
                        ChatColor.YELLOW + " | Quote: " + ChatColor.WHITE + quoteSnippet + " ");
                    
                    TextComponent teleport = new TextComponent(ChatColor.GREEN + "[TP]");
                    String[] c = coords.split(";");
                    String tpCommand = String.format("/tp %s %s %s %s", sender.getName(), c[1], c[2], c[3]);
                    teleport.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, tpCommand));
                    teleport.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Click to teleport to this egg")));
                    
                    message.addExtra(teleport);
                    if (sender instanceof Player player) {
                        player.spigot().sendMessage(message);
                    } else {
                        sender.sendMessage(message.toPlainText());
                    }
                }
                break;

            default:
                sender.sendMessage(ChatColor.RED + "Usage: " + getSyntax());
                break;
        }
    }

    @Override
    public List<String> getSubcommandArguments(CommandSender sender, String[] args) {
        if (args.length == 2) {
            return Arrays.asList("reset_player", "reset_eggs", "list");
        }
        if (args.length == 3 && args[1].equalsIgnoreCase("reset_player")) {
            List<String> players = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                players.add(p.getName());
            }
            return players;
        }
        return new ArrayList<>();
    }
}

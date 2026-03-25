package com.geoffreygx.eggHunt2026.Commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class EggCommand implements CommandExecutor, TabCompleter {
    private final List<SubCommand> subcommands = new ArrayList<>();

    public EggCommand() {
        subcommands.add(new EggPlaceCommand());
        subcommands.add(new EggTopCommand());
        subcommands.add(new EggListCommand());
        subcommands.add(new EggAdminCommand());
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length > 0) {
            for (SubCommand subcommand : subcommands) {
                if (args[0].equalsIgnoreCase(subcommand.getName())) {
                    subcommand.perform(sender, args);
                    return true;
                }
            }
        }

        sender.sendMessage(ChatColor.GOLD + "--- EggHunt Help ---");
        for (SubCommand subcommand : subcommands) {
            sender.sendMessage(ChatColor.YELLOW + subcommand.getSyntax() + " - " + ChatColor.WHITE + subcommand.getDescription());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            for (SubCommand subcommand : subcommands) {
                if (subcommand.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    suggestions.add(subcommand.getName());
                }
            }
            return suggestions;
        } else if (args.length > 1) {
            for (SubCommand subcommand : subcommands) {
                if (args[0].equalsIgnoreCase(subcommand.getName())) {
                    return subcommand.getSubcommandArguments(sender, args);
                }
            }
        }
        return null;
    }
}

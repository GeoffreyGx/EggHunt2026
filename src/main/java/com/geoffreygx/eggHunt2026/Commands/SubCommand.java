package com.geoffreygx.eggHunt2026.Commands;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface SubCommand {
    String getName();
    String getDescription();
    String getSyntax();
    void perform(CommandSender sender, String[] args);
    List<String> getSubcommandArguments(CommandSender sender, String[] args);
}

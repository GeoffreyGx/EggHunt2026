package com.geoffreygx.eggHunt2026.Commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.geoffreygx.eggHunt2026.EggHunt2026;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.block.TileState;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EggPlaceCommand implements SubCommand {

    private final NamespacedKey eggKey = new NamespacedKey(EggHunt2026.getInstance(), "egg_id");
    private static final String EGG_TEXTURE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzhkZTk5NmI1MzA1Yjg3YjdiOWQ1NDljMzdlYWYzN2M2NThlMTQ1YjJkMzg0MDRjMTFhYmFkMjU4NmExN2I0In19fQ==";

    @Override
    public String getName() {
        return "place";
    }

    @Override
    public String getDescription() {
        return "Places an egg with a player skin at your looking position";
    }

    @Override
    public String getSyntax() {
        return "/egg place <username> <quote>";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (!sender.hasPermission("egghunt.place") && !sender.hasPermission("egghunt.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to place eggs!");
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return;
        }

        if (args.length < 3) {
            player.sendMessage(ChatColor.RED + "Usage: " + getSyntax());
            return;
        }

        String username = args[1];
        StringBuilder quoteBuilder = new StringBuilder();
        for (int i = 2; i < args.length; i++) {
            quoteBuilder.append(args[i]).append(" ");
        }
        String quote = quoteBuilder.toString().trim();

        Block targetBlock = player.getTargetBlockExact(5);
        if (targetBlock == null) {
            player.sendMessage(ChatColor.RED + "You are not looking at a block!");
            return;
        }

        Location placeLocation = targetBlock.getLocation().add(0, 1, 0);
        if (placeLocation.getBlock().getType() != Material.AIR) {
            player.sendMessage(ChatColor.RED + "There is already a block there!");
            return;
        }

        Block block = placeLocation.getBlock();
        block.setType(Material.PLAYER_HEAD);
        
        if (block.getState() instanceof Skull skull) {
            // Add metadata immediately
            PersistentDataContainer container = skull.getPersistentDataContainer();
            container.set(eggKey, PersistentDataType.STRING, "true");
            skull.update();

            // Fetch profile asynchronously to not lag the server
            PlayerProfile profile = Bukkit.createProfile(username);
            profile.update().thenAccept(updatedProfile -> {
                Bukkit.getScheduler().runTask(EggHunt2026.getInstance(), () -> {
                    if (block.getLocation().getBlock().getState() instanceof Skull updatedSkull) {
                        updatedSkull.setPlayerProfile(updatedProfile);
                        updatedSkull.update();
                    }
                });
            });
        }

        EggHunt2026.getInstance().getDatabaseManager().addEgg(placeLocation, quote, username);

        player.sendMessage(ChatColor.GREEN + "Egg placed with " + ChatColor.AQUA + username + ChatColor.GREEN + "'s skin and quote: " + ChatColor.YELLOW + quote);
    }

    @Override
    public List<String> getSubcommandArguments(CommandSender sender, String[] args) {
        if (args.length == 2) {
            List<String> suggestions = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                suggestions.add(p.getName());
            }
            return suggestions;
        }
        if (args.length == 3) {
            List<String> list = new ArrayList<>();
            list.add("<quote>");
            return list;
        }
        return new ArrayList<>();
    }
}

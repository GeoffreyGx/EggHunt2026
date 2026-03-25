package com.geoffreygx.eggHunt2026.Listeners;

import com.geoffreygx.eggHunt2026.EggHunt2026;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import java.util.Iterator;

public class EggListener implements Listener {

    private final NamespacedKey eggKey = new NamespacedKey(EggHunt2026.getInstance(), "egg_id");

    @EventHandler
    public void onEggClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.PLAYER_HEAD) return;

        if (block.getState() instanceof TileState tileState) {
            PersistentDataContainer container = tileState.getPersistentDataContainer();
            if (container.has(eggKey, PersistentDataType.STRING)) {
                event.setCancelled(true);
                Player player = event.getPlayer();
                
                boolean success = EggHunt2026.getInstance().getDatabaseManager().redeemEgg(block.getLocation(), player.getUniqueId().toString());
                
                if (success) {
                    String quote = EggHunt2026.getInstance().getDatabaseManager().getEggQuote(block.getLocation());
                    player.sendMessage(ChatColor.GREEN + "You found an egg!");
                    player.sendMessage(ChatColor.YELLOW + "Quote: " + ChatColor.WHITE + quote);
                    
                    // Optionally remove the block or change its state
                    block.setType(Material.AIR);
                } else {
                    player.sendMessage(ChatColor.RED + "This egg has already been found!");
                }
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.PLAYER_HEAD) return;

        if (block.getState() instanceof TileState tileState) {
            PersistentDataContainer container = tileState.getPersistentDataContainer();
            if (container.has(eggKey, PersistentDataType.STRING)) {
                Player player = event.getPlayer();
                if (!player.isOp() && !player.hasPermission("egghunt.place") && !player.hasPermission("egghunt.admin")) {
                    event.setCancelled(true);
                    player.sendMessage(ChatColor.RED + "Only players with permission can break eggs! Right-click to find it.");
                } else {
                    // Remove from DB when broken by authorized player
                    EggHunt2026.getInstance().getDatabaseManager().removeEgg(block.getLocation());
                    player.sendMessage(ChatColor.YELLOW + "Egg removed from database.");
                }
            }
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Iterator<Block> iterator = event.blockList().iterator();
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (block.getType() == Material.PLAYER_HEAD && block.getState() instanceof TileState tileState) {
                if (tileState.getPersistentDataContainer().has(eggKey, PersistentDataType.STRING)) {
                    iterator.remove();
                }
            }
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        Iterator<Block> iterator = event.blockList().iterator();
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (block.getType() == Material.PLAYER_HEAD && block.getState() instanceof TileState tileState) {
                if (tileState.getPersistentDataContainer().has(eggKey, PersistentDataType.STRING)) {
                    iterator.remove();
                }
            }
        }
    }
}

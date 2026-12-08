package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.xShulker;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class ShulkerGuiBlacklistListener implements Listener {

    private final xShulker plugin;

    public ShulkerGuiBlacklistListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui)) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        Set<Material> blacklist = plugin.getConfigManager().getAutoCollectBlacklist();
        if (blacklist.isEmpty()) return;

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        if (isBlacklisted(current, blacklist) || isBlacklisted(cursor, blacklist)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui)) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        Set<Material> blacklist = plugin.getConfigManager().getAutoCollectBlacklist();
        if (blacklist.isEmpty()) return;

        if (isBlacklisted(event.getOldCursor(), blacklist)) {
            event.setCancelled(true);
        }
    }

    private boolean isBlacklisted(ItemStack item, Set<Material> blacklist) {
        return item != null && item.getType() != Material.AIR && blacklist.contains(item.getType());
    }
}
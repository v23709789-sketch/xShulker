package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ChatUtils;
import me.xshulker.xShulker;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class ShulkerGuiBlacklistListener implements Listener {

    private final xShulker plugin;

    public ShulkerGuiBlacklistListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui gui)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Set<Material> blacklist = plugin.getConfigManager().getAutoCollectBlacklist();
        if (blacklist.isEmpty()) return;

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        if (event.getClick() == ClickType.SWAP_OFFHAND) {
            boolean clickedGui = event.getClickedInventory() != null
                    && event.getClickedInventory().equals(gui.getInventory());

            ItemStack offhand = player.getInventory().getItemInOffHand();

            if (clickedGui) {
                if (isBlacklisted(offhand, blacklist)) {
                    event.setCancelled(true);
                    ChatUtils.send(player, plugin.getConfigManager().getMsgBlacklistedItem());
                }
                return;
            }

            if (isBlacklisted(current, blacklist)) {
                event.setCancelled(true);
                ChatUtils.send(player, plugin.getConfigManager().getMsgBlacklistedItem());
            }
            return;
        }

        if (isBlacklisted(current, blacklist) || isBlacklisted(cursor, blacklist)) {
            event.setCancelled(true);
            ChatUtils.send(player, plugin.getConfigManager().getMsgBlacklistedItem());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Set<Material> blacklist = plugin.getConfigManager().getAutoCollectBlacklist();
        if (blacklist.isEmpty()) return;

        if (isBlacklisted(event.getOldCursor(), blacklist)) {
            event.setCancelled(true);
            ChatUtils.send(player, plugin.getConfigManager().getMsgBlacklistedItem());
        }
    }

    private boolean isBlacklisted(ItemStack item, Set<Material> blacklist) {
        return item != null && item.getType() != Material.AIR && blacklist.contains(item.getType());
    }
}
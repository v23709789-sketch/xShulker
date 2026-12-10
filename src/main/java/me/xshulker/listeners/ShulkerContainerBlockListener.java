package me.xshulker.listeners;

import me.xshulker.utils.ChatUtils;
import me.xshulker.utils.ShulkerUtils;
import me.xshulker.xShulker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class ShulkerContainerBlockListener implements Listener {

    private final xShulker plugin;

    public ShulkerContainerBlockListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Set<InventoryType> blocked = plugin.getConfigManager().getBlockedContainers();
        if (blocked.isEmpty()) return;

        Inventory top = event.getView().getTopInventory();
        if (!blocked.contains(top.getType())) return;

        Inventory clicked = event.getClickedInventory();
        if (clicked == null) return;

        ClickType click = event.getClick();
        boolean clickedTop = clicked.equals(top);

        if (click == ClickType.SWAP_OFFHAND) {
            if (clickedTop) {
                ItemStack offhand = player.getInventory().getItemInOffHand();
                if (ShulkerUtils.isShulkerBox(offhand)) {
                    event.setCancelled(true);
                    ChatUtils.send(player, plugin.getConfigManager().getMsgBlockedContainer());
                }
            }
            return;
        }

        if (clickedTop) {
            ItemStack cursor = event.getCursor();
            if (ShulkerUtils.isShulkerBox(cursor)) {
                event.setCancelled(true);
                ChatUtils.send(player, plugin.getConfigManager().getMsgBlockedContainer());
                return;
            }
            if (event.isShiftClick() && ShulkerUtils.isShulkerBox(event.getCurrentItem())) {
                event.setCancelled(true);
                ChatUtils.send(player, plugin.getConfigManager().getMsgBlockedContainer());
            }
            return;
        }

        if (event.isShiftClick() && ShulkerUtils.isShulkerBox(event.getCurrentItem())) {
            event.setCancelled(true);
            ChatUtils.send(player, plugin.getConfigManager().getMsgBlockedContainer());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Set<InventoryType> blocked = plugin.getConfigManager().getBlockedContainers();
        if (blocked.isEmpty()) return;

        Inventory top = event.getView().getTopInventory();
        if (!blocked.contains(top.getType())) return;

        if (!ShulkerUtils.isShulkerBox(event.getOldCursor())) return;

        int topSize = top.getSize();
        for (int slot : event.getRawSlots()) {
            if (slot < topSize) {
                event.setCancelled(true);
                ChatUtils.send(player, plugin.getConfigManager().getMsgBlockedContainer());
                return;
            }
        }
    }
}
package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerUtils;
import me.xshulker.xShulker;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class ShulkerInventoryListener implements Listener {

    private final xShulker plugin;

    public ShulkerInventoryListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClick() != ClickType.RIGHT) return;
        if (event.getInventory().getHolder() instanceof ShulkerGui) return;

        Inventory clicked = event.getClickedInventory();
        if (clicked == null) return;

        ItemStack item = event.getCurrentItem();
        if (!ShulkerUtils.isShulkerBox(item)) return;

        if (clicked.getType() != InventoryType.PLAYER) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);

        int slot = event.getSlot();

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;

            ItemStack current = player.getInventory().getItem(slot);
            if (!ShulkerUtils.isShulkerBox(current)) return;

            openShulker(player, current, slot);
        });
    }

    private void openShulker(Player player, ItemStack item, int slot) {
        String sessionId = plugin.getShulkerManager().createSessionId();

        plugin.getShulkerManager().setSessionId(item, sessionId);
        player.getInventory().setItem(slot, item);

        ItemStack[] contents = plugin.getShulkerManager().getContents(item);

        Component title = ShulkerUtils.buildTitle(
                item,
                plugin.getConfigManager().getShulkerNameFormat()
        );

        new ShulkerGui(title, contents, sessionId)
                .open(player, plugin.getConfigManager().getOpenSound());
    }
}
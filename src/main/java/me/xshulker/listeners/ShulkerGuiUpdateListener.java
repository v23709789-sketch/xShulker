package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerFinder;
import me.xshulker.xShulker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class ShulkerGuiUpdateListener implements Listener {

    private final xShulker plugin;

    public ShulkerGuiUpdateListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui gui)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        syncLater(player, gui);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui gui)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        syncLater(player, gui);
    }

    private void syncLater(Player player, ShulkerGui gui) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof ShulkerGui current)) return;
            if (!current.getSessionId().equals(gui.getSessionId())) return;

            String sessionId = gui.getSessionId();
            ItemStack shulker = ShulkerFinder.find(player, sessionId, plugin.getShulkerManager());

            if (shulker == null) return;

            ItemStack[] contents = new ItemStack[27];

            for (int i = 0; i < 27; i++) {
                contents[i] = gui.getInventory().getItem(i);
            }

            plugin.getShulkerManager().setContents(shulker, contents);
            ShulkerFinder.update(player, shulker, sessionId, plugin.getShulkerManager());
        });
    }
}
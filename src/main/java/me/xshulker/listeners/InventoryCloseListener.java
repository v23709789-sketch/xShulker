package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerFinder;
import me.xshulker.utils.SoundUtils;
import me.xshulker.xShulker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryCloseListener implements Listener {

    private final xShulker plugin;

    public InventoryCloseListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShulkerGui gui)) return;
        if (!(event.getPlayer() instanceof Player player)) return;

        String sessionId = gui.getSessionId();
        ItemStack shulker = ShulkerFinder.find(player, sessionId, plugin.getShulkerManager());

        ItemStack[] contents = new ItemStack[27];

        for (int i = 0; i < 27; i++) {
            contents[i] = event.getInventory().getItem(i);
        }

        if (shulker != null) {
            plugin.getShulkerManager().setContents(shulker, contents);
            plugin.getShulkerManager().setSessionId(shulker, null);
            ShulkerFinder.update(player, shulker, sessionId, plugin.getShulkerManager());
        } else {
            for (ItemStack item : contents) {
                if (item == null) continue;

                var leftover = player.getInventory().addItem(item);

                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }

        SoundUtils.play(player, plugin.getConfigManager().getCloseSound());
    }
}
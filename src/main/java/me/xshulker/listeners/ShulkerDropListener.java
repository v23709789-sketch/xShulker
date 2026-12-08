package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerUtils;
import me.xshulker.xShulker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;

public class ShulkerDropListener implements Listener {

    public final xShulker plugin;

    public ShulkerDropListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof ShulkerGui)) return;
        if (!ShulkerUtils.isShulkerBox(event.getItemDrop().getItemStack())) return;

        event.setCancelled(true);
    }
}
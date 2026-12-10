package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerFinder;
import me.xshulker.xShulker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PlayerQuitListener implements Listener {

    private final xShulker plugin;

    public PlayerQuitListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Inventory top = player.getOpenInventory().getTopInventory();
        if (!(top.getHolder() instanceof ShulkerGui gui)) return;

        String sessionId = gui.getSessionId();
        ItemStack shulker = ShulkerFinder.find(player, sessionId, plugin.getShulkerManager());
        if (shulker == null) return;

        ItemStack[] contents = new ItemStack[27];
        for (int i = 0; i < 27; i++) contents[i] = top.getItem(i);

        plugin.getShulkerManager().setContents(shulker, contents);
        plugin.getShulkerManager().setSessionId(shulker, null);
        ShulkerFinder.update(player, shulker, sessionId, plugin.getShulkerManager());
    }
}
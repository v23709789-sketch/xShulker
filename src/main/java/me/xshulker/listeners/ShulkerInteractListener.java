
package me.xshulker.listeners;

import me.xshulker.gui.ShulkerGui;
import me.xshulker.utils.ShulkerUtils;
import me.xshulker.xShulker;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;

public class ShulkerInteractListener implements Listener {

    private final xShulker plugin;

    public ShulkerInteractListener(xShulker plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!ShulkerUtils.isShulkerBox(item)) return;

        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Decision decision = decide(player, action);

        if (decision == Decision.NONE) return;

        if (decision == Decision.OPEN) {
            event.setCancelled(true);
            openShulker(player, item);
            return;
        }

        if (decision == Decision.PLACE && !player.hasPermission("xshulker.place")) {
            event.setCancelled(true);
        }
    }

    private enum Decision {
        NONE,
        OPEN,
        PLACE
    }

    private Decision decide(Player player, Action action) {
        String method = plugin.getConfigManager().getOpenMethod();
        boolean sneaking = player.isSneaking();
        boolean onBlock = action == Action.RIGHT_CLICK_BLOCK;

        return switch (method) {
            case "always" -> Decision.OPEN;
            case "shift" -> sneaking ? Decision.OPEN : Decision.PLACE;
            case "sneak", "shift-place" -> sneaking ? Decision.PLACE : Decision.OPEN;
            default -> {
                if (!plugin.getConfigManager().isSmartPlacement()) {
                    yield Decision.OPEN;
                }
                yield onBlock ? Decision.PLACE : Decision.OPEN;
            }
        };
    }

    private void openShulker(Player player, ItemStack item) {
        String sessionId = plugin.getShulkerManager().createSessionId();

        plugin.getShulkerManager().setSessionId(item, sessionId);
        player.getInventory().setItemInMainHand(item);

        ItemStack[] contents = plugin.getShulkerManager().getContents(item);

        Component title = ShulkerUtils.buildTitle(
                item,
                plugin.getConfigManager().getShulkerNameFormat()
        );

        new ShulkerGui(title, contents, sessionId)
                .open(player, plugin.getConfigManager().getOpenSound());
    }
}

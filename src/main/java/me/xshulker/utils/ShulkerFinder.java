package me.xshulker.utils;

import me.xshulker.managers.ShulkerManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ShulkerFinder {

    private ShulkerFinder() {
    }

    public static ItemStack find(Player player, String sessionId, ShulkerManager manager) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();

        if (ShulkerUtils.isShulkerBox(mainHand)
                && sessionId.equals(manager.getSessionId(mainHand))) {
            return mainHand;
        }

        ItemStack offHand = player.getInventory().getItemInOffHand();

        if (ShulkerUtils.isShulkerBox(offHand)
                && sessionId.equals(manager.getSessionId(offHand))) {
            return offHand;
        }

        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (ShulkerUtils.isShulkerBox(item)
                    && sessionId.equals(manager.getSessionId(item))) {
                return item;
            }
        }

        return null;
    }

    public static void update(Player player, ItemStack shulker, String sessionId, ShulkerManager manager) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();

        if (ShulkerUtils.isShulkerBox(mainHand)
                && sessionId.equals(manager.getSessionId(mainHand))) {
            player.getInventory().setItemInMainHand(shulker);
            return;
        }

        ItemStack offHand = player.getInventory().getItemInOffHand();

        if (ShulkerUtils.isShulkerBox(offHand)
                && sessionId.equals(manager.getSessionId(offHand))) {
            player.getInventory().setItemInOffHand(shulker);
            return;
        }

        ItemStack[] storage = player.getInventory().getStorageContents();

        for (int i = 0; i < storage.length; i++) {
            ItemStack item = storage[i];

            if (ShulkerUtils.isShulkerBox(item)
                    && sessionId.equals(manager.getSessionId(item))) {
                player.getInventory().setItem(i, shulker);
                return;
            }
        }
    }
}
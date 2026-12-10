
package me.xshulker.managers;

import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class ShulkerManager {

    private final NamespacedKey sessionKey;

    public ShulkerManager(JavaPlugin plugin) {
        this.sessionKey = new NamespacedKey(plugin, "open_session");
    }

    public ItemStack[] getContents(ItemStack shulkerItem) {
        if (shulkerItem == null || shulkerItem.getType().isAir()) {
            return new ItemStack[27];
        }

        ItemMeta meta = shulkerItem.getItemMeta();

        if (!(meta instanceof BlockStateMeta blockMeta)) {
            return new ItemStack[27];
        }

        BlockState state = blockMeta.getBlockState();

        if (!(state instanceof ShulkerBox box)) {
            return new ItemStack[27];
        }

        ItemStack[] contents = new ItemStack[27];

        for (int i = 0; i < 27; i++) {
            ItemStack item = box.getInventory().getItem(i);
            contents[i] = item == null ? null : item.clone();
        }

        return contents;
    }

    public void setContents(ItemStack shulkerItem, ItemStack[] contents) {
        if (shulkerItem == null || contents == null) return;

        ItemMeta meta = shulkerItem.getItemMeta();

        if (!(meta instanceof BlockStateMeta blockMeta)) return;

        BlockState state = blockMeta.getBlockState();

        if (!(state instanceof ShulkerBox box)) return;

        ItemStack[] cloned = new ItemStack[27];

        for (int i = 0; i < 27; i++) {
            if (i < contents.length && contents[i] != null) {
                cloned[i] = contents[i].clone();
            }
        }

        box.getInventory().setContents(cloned);
        blockMeta.setBlockState(box);
        shulkerItem.setItemMeta(blockMeta);
    }

    public String createSessionId() {
        return UUID.randomUUID().toString();
    }

    public String getSessionId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;

        return item.getItemMeta()
                .getPersistentDataContainer()
                .get(sessionKey, PersistentDataType.STRING);
    }

    public void setSessionId(ItemStack item, String sessionId) {
        if (item == null) return;

        ItemMeta meta = item.getItemMeta();

        if (meta == null) return;

        if (sessionId == null) {
            meta.getPersistentDataContainer().remove(sessionKey);
        } else {
            meta.getPersistentDataContainer().set(
                    sessionKey,
                    PersistentDataType.STRING,
                    sessionId
            );
        }

        item.setItemMeta(meta);
    }
}

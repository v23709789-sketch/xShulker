package me.xshulker.gui;

import me.xshulker.utils.SoundUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShulkerGui implements InventoryHolder {

    private final Inventory inventory;
    private final String sessionId;

    public ShulkerGui(Component title, ItemStack[] contents, String sessionId) {
        this.sessionId = sessionId;
        this.inventory = Bukkit.createInventory(this, 27, title);

        if (contents != null) {
            int limit = Math.min(contents.length, 27);
            for (int i = 0; i < limit; i++) {
                if (contents[i] != null) inventory.setItem(i, contents[i]);
            }
        }
    }

    public void open(Player player, String openSound) {
        player.openInventory(inventory);
        SoundUtils.play(player, openSound);
    }

    public String getSessionId() {
        return sessionId;
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
package me.xshulker.managers;

import me.xshulker.utils.ShulkerUtils;
import me.xshulker.utils.SoundUtils;
import me.xshulker.xShulker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class AutoCollectManager {

    private final xShulker plugin;
    private BukkitTask task;
    private Set<Material> priorityItems = Collections.emptySet();

    public AutoCollectManager(xShulker plugin) {
        this.plugin = plugin;
    }

    public void start() {
        reloadPriority();

        if (!plugin.getConfigManager().isAutoCollectEnabled()) return;

        int interval = plugin.getConfigManager().getAutoCollectInterval();

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                try {
                    tryCollect(player);
                } catch (Exception ex) {
                    plugin.getLogger().warning("AutoCollect error for " + player.getName() + ": " + ex.getMessage());
                }
            }
        }, interval, interval);
    }

    public void reloadPriority() {
        this.priorityItems = plugin.getConfig()
                .getStringList("settings.auto-collect.priority-items")
                .stream()
                .map(s -> {
                    try {
                        return Material.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private void tryCollect(Player player) {
        if (plugin.getConfigManager().isAutoCollectOnlyWhenFull()
                && player.getInventory().firstEmpty() != -1) return;

        ItemStack[] storage = player.getInventory().getStorageContents();

        ItemStack shulker = null;
        int shulkerSlot = -1;

        for (int i = 0; i < storage.length; i++) {
            if (ShulkerUtils.isShulkerBox(storage[i])) {
                shulker = storage[i];
                shulkerSlot = i;
                break;
            }
        }

        if (shulker == null) return;

        ItemStack[] contents = plugin.getShulkerManager().getContents(shulker);

        double maxDist = plugin.getConfigManager().getAutoCollectMaxDistance();
        Set<Material> blacklist = plugin.getConfigManager().getAutoCollectBlacklist();

        List<Item> drops = new ArrayList<>();

        for (Entity entity : player.getNearbyEntities(maxDist, maxDist, maxDist)) {
            if (entity instanceof Item item) {
                if (!blacklist.contains(item.getItemStack().getType())) {
                    drops.add(item);
                }
            }
        }

        drops.sort((a, b) -> {
            boolean pa = priorityItems.contains(a.getItemStack().getType());
            boolean pb = priorityItems.contains(b.getItemStack().getType());

            if (pa == pb) return 0;
            return pa ? -1 : 1;
        });

        boolean collected = false;

        for (Item dropEntity : drops) {
            if (dropEntity.isDead()) continue;

            ItemStack drop = dropEntity.getItemStack();
            int remaining = drop.getAmount();

            for (int i = 0; i < contents.length && remaining > 0; i++) {
                ItemStack slot = contents[i];

                if (slot == null) {
                    int add = Math.min(remaining, drop.getMaxStackSize());
                    ItemStack clone = drop.clone();
                    clone.setAmount(add);
                    contents[i] = clone;
                    remaining -= add;
                } else if (slot.isSimilar(drop) && slot.getAmount() < slot.getMaxStackSize()) {
                    int space = slot.getMaxStackSize() - slot.getAmount();
                    int add = Math.min(remaining, space);
                    slot.setAmount(slot.getAmount() + add);
                    remaining -= add;
                }
            }

            if (remaining <= 0) {
                dropEntity.remove();
                collected = true;
            } else if (remaining < drop.getAmount()) {
                drop.setAmount(remaining);
                dropEntity.setItemStack(drop);
                collected = true;
            }
        }

        if (collected) {
            plugin.getShulkerManager().setContents(shulker, contents);
            player.getInventory().setItem(shulkerSlot, shulker);
            SoundUtils.play(player, plugin.getConfigManager().getPickupSound());
        }
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
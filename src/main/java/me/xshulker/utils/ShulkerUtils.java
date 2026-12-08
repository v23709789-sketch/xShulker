package me.xshulker.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class ShulkerUtils {

    private ShulkerUtils() {
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isShulkerBox(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        return item.getType().name().endsWith("SHULKER_BOX");
    }

    public static String getTranslationKey(Material material) {
        if (material == null || material == Material.AIR) return "block.minecraft.air";
        String id = material.getKey().getKey();
        if (material.isBlock()) return "block.minecraft." + id;
        if (material.isItem()) return "item.minecraft." + id;
        return "block.minecraft." + id;
    }

    public static Component getDisplayNameComponent(ItemStack item) {
        return Component.translatable(getTranslationKey(item.getType()));
    }

    public static Component buildTitle(ItemStack item, String format) {
        Component name = getDisplayNameComponent(item);
        if (format == null || format.isEmpty() || format.equals("{shulker_name}")) {
            return name;
        }
        String plain = LegacyComponentSerializer.legacySection().serialize(name);
        return Component.text(format.replace("{shulker_name}", plain));
    }
}
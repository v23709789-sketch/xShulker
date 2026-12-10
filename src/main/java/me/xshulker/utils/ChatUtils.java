package me.xshulker.utils;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

public final class ChatUtils {

    private ChatUtils() {
    }

    public static void send(Player player, String message) {
        if (message == null || message.isEmpty()) return;
        player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(message));
    }
}
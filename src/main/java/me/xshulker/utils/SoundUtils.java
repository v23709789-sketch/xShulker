package me.xshulker.utils;

import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class SoundUtils {

    private SoundUtils() {
    }

    public static void play(Player player, String soundName) {
        try {
            Sound sound = Sound.valueOf(soundName.toUpperCase());
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
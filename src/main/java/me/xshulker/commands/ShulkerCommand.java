package me.xshulker.commands;

import me.xshulker.utils.ChatUtils;
import me.xshulker.xShulker;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ShulkerCommand implements CommandExecutor {

    private final xShulker plugin;

    public ShulkerCommand(xShulker plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("xshulker.reload")) {
                if (sender instanceof Player player) {
                    ChatUtils.send(player, plugin.getConfigManager().getMsgNoPermission());
                }
                return true;
            }

            plugin.getConfigManager().load();
            plugin.getAutoCollectManager().stop();
            plugin.getAutoCollectManager().start();

            if (sender instanceof Player player) {
                ChatUtils.send(player, plugin.getConfigManager().getMsgReloaded());
            } else {
                sender.sendMessage("Config reloaded.");
            }
        }
        return true;
    }
}
package me.xshulker;

import me.xshulker.commands.ShulkerCommand;
import me.xshulker.config.ConfigManager;
import me.xshulker.listeners.InventoryCloseListener;
import me.xshulker.listeners.PlayerQuitListener;
import me.xshulker.listeners.ShulkerContainerBlockListener;
import me.xshulker.listeners.ShulkerDropListener;
import me.xshulker.listeners.ShulkerGuiBlacklistListener;
import me.xshulker.listeners.ShulkerGuiUpdateListener;
import me.xshulker.listeners.ShulkerInteractListener;
import me.xshulker.listeners.ShulkerInventoryListener;
import me.xshulker.managers.AutoCollectManager;
import me.xshulker.managers.ShulkerManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class xShulker extends JavaPlugin {

    private static xShulker instance;
    private ConfigManager configManager;
    private ShulkerManager shulkerManager;
    private AutoCollectManager autoCollectManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.shulkerManager = new ShulkerManager(this);
        this.autoCollectManager = new AutoCollectManager(this);

        configManager.load();

        getServer().getPluginManager().registerEvents(new ShulkerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerInventoryListener(this), this);
        getServer().getPluginManager().registerEvents(new InventoryCloseListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerGuiUpdateListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerDropListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerGuiBlacklistListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerContainerBlockListener(this), this);

        Objects.requireNonNull(getCommand("xshulker")).setExecutor(new ShulkerCommand(this));

        autoCollectManager.start();
    }

    @Override
    public void onDisable() {
        if (autoCollectManager != null) autoCollectManager.stop();
    }

    @SuppressWarnings("unused")
    public static xShulker getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ShulkerManager getShulkerManager() {
        return shulkerManager;
    }

    public AutoCollectManager getAutoCollectManager() {
        return autoCollectManager;
    }
}
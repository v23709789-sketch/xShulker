package me.xshulker.config;

import me.xshulker.xShulker;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryType;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class ConfigManager {

    private final xShulker plugin;
    private String openMethod;
    private boolean smartPlacement;
    private String shulkerNameFormat;
    private Set<Material> blacklistedItems = new HashSet<>();
    private String openSound;
    private String closeSound;
    private String pickupSound;

    private boolean autoCollectEnabled;
    private int autoCollectInterval;
    private double autoCollectMaxDistance;
    private boolean autoCollectOnlyWhenFull;
    private Set<Material> autoCollectBlacklist = new HashSet<>();
    private Set<InventoryType> blockedContainers = new HashSet<>();

    private String msgBlacklistedItem;
    private String msgBlockedContainer;
    private String msgNoPermission;
    private String msgReloaded;

    public ConfigManager(xShulker plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        var cfg = plugin.getConfig();

        this.openMethod = cfg.getString("settings.open-method", "smart").toLowerCase();
        this.smartPlacement = cfg.getBoolean("settings.smart-placement", true);
        this.shulkerNameFormat = cfg.getString("settings.shulker-name-format", "{shulker_name}");

        this.openSound = cfg.getString("sounds.open", "BLOCK_SHULKER_BOX_OPEN");
        this.closeSound = cfg.getString("sounds.close", "BLOCK_SHULKER_BOX_CLOSE");
        this.pickupSound = cfg.getString("sounds.pickup", "ENTITY_ITEM_PICKUP");

        blacklistedItems = parseMaterials(cfg.getStringList("settings.blacklisted-items"));

        autoCollectEnabled = cfg.getBoolean("settings.auto-collect.enabled", true);
        autoCollectInterval = cfg.getInt("settings.auto-collect.check-interval", 20);
        autoCollectMaxDistance = cfg.getDouble("settings.auto-collect.max-distance", 1.5);
        autoCollectOnlyWhenFull = cfg.getBoolean("settings.auto-collect.only-when-inventory-full", true);
        autoCollectBlacklist = parseMaterials(cfg.getStringList("settings.auto-collect.blacklist"));

        blockedContainers = cfg.getStringList("blocked-containers").stream()
                .map(String::toUpperCase)
                .map(name -> {
                    try { return InventoryType.valueOf(name); }
                    catch (IllegalArgumentException e) { return null; }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        this.msgBlacklistedItem = cfg.getString("messages.blacklisted-item", "");
        this.msgBlockedContainer = cfg.getString("messages.blocked-container", "");
        this.msgNoPermission = cfg.getString("messages.no-permission", "");
        this.msgReloaded = cfg.getString("messages.reloaded", "");
    }

    private Set<Material> parseMaterials(List<String> list) {
        return list.stream()
                .map(String::toUpperCase)
                .map(name -> {
                    try { return Material.valueOf(name); }
                    catch (IllegalArgumentException e) { return null; }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public String getOpenMethod() { return openMethod; }
    public boolean isSmartPlacement() { return smartPlacement; }
    public String getShulkerNameFormat() { return shulkerNameFormat; }
    public Set<Material> getBlacklistedItems() { return blacklistedItems; }
    public String getOpenSound() { return openSound; }
    public String getCloseSound() { return closeSound; }
    public String getPickupSound() { return pickupSound; }
    public boolean isAutoCollectEnabled() { return autoCollectEnabled; }
    public int getAutoCollectInterval() { return autoCollectInterval; }
    public double getAutoCollectMaxDistance() { return autoCollectMaxDistance; }
    public boolean isAutoCollectOnlyWhenFull() { return autoCollectOnlyWhenFull; }
    public Set<Material> getAutoCollectBlacklist() { return autoCollectBlacklist; }
    public Set<InventoryType> getBlockedContainers() { return blockedContainers; }
    public String getMsgBlacklistedItem() { return msgBlacklistedItem; }
    public String getMsgBlockedContainer() { return msgBlockedContainer; }
    public String getMsgNoPermission() { return msgNoPermission; }
    public String getMsgReloaded() { return msgReloaded; }
}
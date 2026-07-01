package com.xen.customenchants.expansion;

import com.xen.customenchants.manager.EnchantRegistry;
import com.xen.customenchants.nbt.NbtItemService;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Collectors;

public class CustomEnchantsExpansion extends PlaceholderExpansion {

    private final JavaPlugin plugin;
    private final EnchantRegistry registry;

    public CustomEnchantsExpansion(JavaPlugin plugin, EnchantRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "customenchants";
    }

    @Override
    public @NotNull String getAuthor() {
        return "xen";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (!(offlinePlayer instanceof Player) || !offlinePlayer.isOnline()) {
            return "";
        }
        Player player = (Player) offlinePlayer;
        ItemStack held = player.getInventory().getItemInMainHand();

        switch (params.toLowerCase()) {
            case "helditem_count":
                return String.valueOf(NbtItemService.getEnchants(held).size());
            case "helditem_list":
                Map<String, Integer> enchants = NbtItemService.getEnchants(held);
                if (enchants.isEmpty()) {
                    return "None";
                }
                return enchants.entrySet().stream()
                        .map(e -> registry.get(e.getKey())
                                .map(ce -> ce.getDisplayName() + " " + e.getValue())
                                .orElse(e.getKey() + " " + e.getValue()))
                        .collect(Collectors.joining(", "));
            default:
                return null;
        }
    }
}

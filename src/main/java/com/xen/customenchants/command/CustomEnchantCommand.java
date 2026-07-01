package com.xen.customenchants.command;

import com.xen.customenchants.enchant.CustomEnchant;
import com.xen.customenchants.manager.EnchantRegistry;
import com.xen.customenchants.manager.ItemLoreManager;
import com.xen.customenchants.nbt.NbtItemService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomEnchantCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final EnchantRegistry registry;
    private final ItemLoreManager loreManager;

    public CustomEnchantCommand(JavaPlugin plugin, EnchantRegistry registry, ItemLoreManager loreManager) {
        this.plugin = plugin;
        this.registry = registry;
        this.loreManager = loreManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }
        Player player = (Player) sender;

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give":
                return handleGive(player, args);
            case "remove":
                return handleRemove(player, args);
            case "list":
                return handleList(player);
            case "info":
                return handleInfo(player);
            default:
                sendUsage(player);
                return true;
        }
    }

    private boolean handleGive(Player player, String[] args) {
        if (!player.hasPermission("customenchants.give")) {
            player.sendMessage(colorize("&cYou don't have permission to do that."));
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(colorize("&cUsage: /customenchant give <enchant> [level]"));
            return true;
        }

        java.util.Optional<CustomEnchant> enchantOpt = registry.get(args[1]);
        if (!enchantOpt.isPresent()) {
            player.sendMessage(colorize("&cUnknown enchant: &e" + args[1] + "&c. Use /customenchant info to see options."));
            return true;
        }
        CustomEnchant enchant = enchantOpt.get();

        int level = 1;
        if (args.length >= 3) {
            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                player.sendMessage(colorize("&cLevel must be a number."));
                return true;
            }
        }
        if (level < 1 || level > enchant.getMaxLevel()) {
            player.sendMessage(colorize("&c" + enchant.getDisplayName() + " supports levels 1-" + enchant.getMaxLevel() + "."));
            return true;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (held == null || held.getType().isAir()) {
            player.sendMessage(colorize("&cYou must be holding an item."));
            return true;
        }

        ItemStack updated = NbtItemService.applyEnchant(held, enchant.getId(), level);
        updated = loreManager.refreshLore(updated);
        player.getInventory().setItemInMainHand(updated);

        player.sendMessage(colorize("&aApplied &e" + enchant.getDisplayName() + " " + level + " &ato your held item."));
        return true;
    }

    private boolean handleRemove(Player player, String[] args) {
        if (!player.hasPermission("customenchants.give")) {
            player.sendMessage(colorize("&cYou don't have permission to do that."));
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(colorize("&cUsage: /customenchant remove <enchant>"));
            return true;
        }

        ItemStack held = player.getInventory().getItemInMainHand();
        if (held == null || held.getType().isAir()) {
            player.sendMessage(colorize("&cYou must be holding an item."));
            return true;
        }

        ItemStack updated = NbtItemService.removeEnchant(held, args[1]);
        updated = loreManager.refreshLore(updated);
        player.getInventory().setItemInMainHand(updated);

        player.sendMessage(colorize("&aRemoved &e" + args[1] + " &afrom your held item (if it was present)."));
        return true;
    }

    private boolean handleList(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held == null || held.getType().isAir()) {
            player.sendMessage(colorize("&cYou must be holding an item."));
            return true;
        }

        Map<String, Integer> enchants = NbtItemService.getEnchants(held);
        if (enchants.isEmpty()) {
            player.sendMessage(colorize("&7This item has no custom enchants."));
            return true;
        }

        player.sendMessage(colorize("&6Custom enchants on this item:"));
        for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
            registry.get(entry.getKey()).ifPresent(enchant ->
                    player.sendMessage(colorize("&7 - &e" + enchant.getDisplayName() + " &7Level &e" + entry.getValue())));
        }
        return true;
    }

    private boolean handleInfo(Player player) {
        player.sendMessage(colorize("&6Available custom enchants:"));
        for (CustomEnchant enchant : registry.getAll()) {
            player.sendMessage(colorize("&7 - &e" + enchant.getDisplayName()
                    + " &7(id: " + enchant.getId() + ", max level: " + enchant.getMaxLevel() + ")"));
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(colorize("&6CustomEnchants commands:"));
        player.sendMessage(colorize("&e/customenchant give <enchant> [level] &7- apply to held item"));
        player.sendMessage(colorize("&e/customenchant remove <enchant> &7- remove from held item"));
        player.sendMessage(colorize("&e/customenchant list &7- list enchants on held item"));
        player.sendMessage(colorize("&e/customenchant info &7- list all available enchants"));
    }

    private String colorize(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("give", "remove", "list", "info"), args[0]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove"))) {
            return filter(registry.getAll().stream().map(CustomEnchant::getId).collect(Collectors.toList()), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return filter(List.of("1", "2", "3"), args[2]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> options, String input) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(input.toLowerCase()))
                .collect(Collectors.toList());
    }
}

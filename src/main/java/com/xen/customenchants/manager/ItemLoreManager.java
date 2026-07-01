package com.xen.customenchants.manager;

import com.xen.customenchants.enchant.CustomEnchant;
import com.xen.customenchants.nbt.NbtItemService;
import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ItemLoreManager {

    private static final String LORE_START = ChatColor.DARK_GRAY + "" + ChatColor.STRIKETHROUGH + "" + ChatColor.RESET
            + " " + ChatColor.GOLD + "Custom Enchants:";
    private static final String LORE_END_MARKER = "__CE_LORE_END__"; 

    private final EnchantRegistry registry;

    public ItemLoreManager(EnchantRegistry registry) {
        this.registry = registry;
    }

    public ItemStack refreshLore(ItemStack item) {
        Map<String, Integer> enchantData = NbtItemService.getEnchants(item);

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        removeExistingEnchantBlock(lore);

        if (!enchantData.isEmpty()) {
            lore.add(LORE_START);
            for (Map.Entry<String, Integer> entry : enchantData.entrySet()) {
                registry.get(entry.getKey()).ifPresent(enchant -> {
                    String roman = toRoman(entry.getValue());
                    lore.add(ChatColor.AQUA + " • " + enchant.getDisplayName() + " " + roman);
                });
            }
        }

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private void removeExistingEnchantBlock(List<String> lore) {
        int startIndex = lore.indexOf(LORE_START);
        if (startIndex == -1) {
            return;
        }
        while (lore.size() > startIndex) {
            lore.remove(startIndex);
        }
    }

    private String toRoman(int number) {
        switch (number) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(number);
        }
    }
}

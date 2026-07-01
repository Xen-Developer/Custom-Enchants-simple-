package com.xen.customenchants.nbt;

import de.tr7zw.changeme.nbtapi.NBT;
import de.tr7zw.changeme.nbtapi.iface.ReadWriteNBT;
import de.tr7zw.changeme.nbtapi.iface.ReadableItemNBT;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NbtItemService {

    private NbtItemService() {
    }

    public static ItemStack applyEnchant(ItemStack item, String enchantId, int level) {
        if (item == null) return null;
        NBT.modify(item, nbt -> {
            Map<String, Integer> current = readEnchants(nbt);
            current.put(enchantId.toLowerCase(), level);
            writeEnchants(nbt, current);
        });
        return item; // Return the explicitly passed item wrapper
    }

    public static ItemStack removeEnchant(ItemStack item, String enchantId) {
        if (item == null) return null;
        NBT.modify(item, nbt -> {
            Map<String, Integer> current = readEnchants(nbt);
            current.remove(enchantId.toLowerCase());
            writeEnchants(nbt, current);
        });
        return item; // Return the explicitly passed item wrapper
    }

    public static Map<String, Integer> getEnchants(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return new LinkedHashMap<>();
        }
        // Explicitly type the lambda parameter to ReadableItemNBT to resolve ambiguity
        return NBT.get(item, (ReadableItemNBT nbt) -> readEnchants((ReadWriteNBT) nbt));
    }

    public static int getLevel(ItemStack item, String enchantId) {
        Map<String, Integer> enchants = getEnchants(item);
        return enchants.getOrDefault(enchantId.toLowerCase(), 0);
    }

    public static boolean hasEnchant(ItemStack item, String enchantId) {
        return getLevel(item, enchantId) > 0;
    }

    private static Map<String, Integer> readEnchants(ReadWriteNBT nbt) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String raw = nbt.getString(NbtKeys.ENCHANT_LIST);
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        List<String> ids = Arrays.asList(raw.split(","));
        for (String id : ids) {
            if (id.isEmpty()) continue;
            Integer level = nbt.getInteger(NbtKeys.levelKey(id));
            map.put(id, Math.max(level != null ? level : 1, 1));
        }
        return map;
    }

    private static void writeEnchants(ReadWriteNBT nbt, Map<String, Integer> enchants) {
        if (enchants.isEmpty()) {
            nbt.removeKey(NbtKeys.ENCHANT_LIST);
            return;
        }
        List<String> ids = new ArrayList<>(enchants.keySet());
        nbt.setString(NbtKeys.ENCHANT_LIST, String.join(",", ids));
        for (Map.Entry<String, Integer> entry : enchants.entrySet()) {
            nbt.setInteger(NbtKeys.levelKey(entry.getKey()), entry.getValue());
        }
    }
}

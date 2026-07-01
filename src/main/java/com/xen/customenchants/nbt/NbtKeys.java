package com.xen.customenchants.nbt;

public final class NbtKeys {

    private NbtKeys() {
    }
// boring shit yeah
    public static final String ROOT = "CustomEnchants";

    public static final String ENCHANT_LIST = ROOT + "_enchants";

    public static String levelKey(String enchantId) {
        return ROOT + "_level_" + enchantId;
    }
}

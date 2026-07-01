package com.xen.customenchants.manager;

import com.xen.customenchants.enchant.CustomEnchant;
import com.xen.customenchants.enchant.ExplosiveEnchant;
import com.xen.customenchants.enchant.FrostbiteEnchant;
import com.xen.customenchants.enchant.LifestealEnchant;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class EnchantRegistry {

    private final Map<String, CustomEnchant> enchants = new LinkedHashMap<>();

    public EnchantRegistry() {
        register(new LifestealEnchant());
        register(new FrostbiteEnchant());
        register(new ExplosiveEnchant());
    }

    private void register(CustomEnchant enchant) {
        enchants.put(enchant.getId().toLowerCase(), enchant);
    }

    public Optional<CustomEnchant> get(String id) {
        return Optional.ofNullable(enchants.get(id.toLowerCase()));
    }

    public Collection<CustomEnchant> getAll() {
        return enchants.values();
    }
}

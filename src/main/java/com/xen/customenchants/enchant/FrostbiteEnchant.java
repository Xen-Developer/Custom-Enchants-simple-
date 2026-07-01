package com.xen.customenchants.enchant;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class FrostbiteEnchant implements CustomEnchant {

    @Override
    public String getId() {
        return "frostbite";
    }

    @Override
    public String getDisplayName() {
        return "Frostbite";
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public void onHit(LivingEntity attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        int durationTicks = (20 * (level + 1)); // 2s / 3s / 4s
        int amplifier = level - 1; // Slowness I / II / III

        victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, amplifier, false, true, true));
    }
}

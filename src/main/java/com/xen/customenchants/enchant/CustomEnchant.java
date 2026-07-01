package com.xen.customenchants.enchant;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface CustomEnchant {
    String getId();
    String getDisplayName();
    int getMaxLevel();
    void onHit(LivingEntity attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event);
}

package com.xen.customenchants.enchant;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class LifestealEnchant implements CustomEnchant {

    @Override
    public String getId() {
        return "lifesteal";
    }

    @Override
    public String getDisplayName() {
        return "Lifesteal";
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public void onHit(LivingEntity attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double healPercent = 0.10 * level;
        double healAmount = event.getFinalDamage() * healPercent;

        double maxHealth = attacker.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double newHealth = Math.min(attacker.getHealth() + healAmount, maxHealth);
        attacker.setHealth(newHealth);
    }
}

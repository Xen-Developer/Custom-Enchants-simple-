package com.xen.customenchants.enchant;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ExplosiveEnchant implements CustomEnchant {

    @Override
    public String getId() {
        return "explosive";
    }

    @Override
    public String getDisplayName() {
        return "Explosive";
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public void onHit(LivingEntity attacker, LivingEntity victim, int level, EntityDamageByEntityEvent event) {
        double radius = 1.5 + (level * 0.5); // 2.0 / 2.5 / 3.0 blocks
        double splashPercent = 0.15 * level; // 15% / 30% / 45% of the original hit
        double splashDamage = event.getFinalDamage() * splashPercent;

        Location loc = victim.getLocation();
        
        // Use getNearbyEntities with x, y, z dimensions and filter down to LivingEntity
        loc.getWorld().getNearbyEntities(loc, radius, radius, radius).stream()
                .filter(entity -> entity instanceof LivingEntity)
                .map(entity -> (LivingEntity) entity)
                .filter(entity -> !entity.equals(victim) && !entity.equals(attacker))
                .forEach(entity -> entity.damage(splashDamage, attacker));

        victim.getWorld().spawnParticle(org.bukkit.Particle.EXPLOSION_NORMAL, loc, 8, 0.3, 0.3, 0.3);
    }
}

package com.xen.customenchants.listener;

import com.xen.customenchants.enchant.CustomEnchant;
import com.xen.customenchants.manager.EnchantRegistry;
import com.xen.customenchants.nbt.NbtItemService;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class CombatListener implements Listener {

    private final JavaPlugin plugin;
    private final EnchantRegistry registry;

    public CombatListener(JavaPlugin plugin, EnchantRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }

        Player attacker = (Player) event.getDamager();
        LivingEntity victim = (LivingEntity) event.getEntity();
        ItemStack heldItem = attacker.getInventory().getItemInMainHand();

        if (heldItem == null || heldItem.getType().isAir()) {
            return;
        }

        Map<String, Integer> enchantsOnItem = NbtItemService.getEnchants(heldItem);
        if (enchantsOnItem.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Integer> entry : enchantsOnItem.entrySet()) {
            registry.get(entry.getKey()).ifPresent(enchant ->
                    safeTrigger(enchant, attacker, victim, entry.getValue(), event));
        }
    }

    private void safeTrigger(CustomEnchant enchant, Player attacker, LivingEntity victim, int level,
                              EntityDamageByEntityEvent event) {
        try {
            enchant.onHit(attacker, victim, level, event);
        } catch (Exception ex) {
            plugin.getLogger().warning("Custom enchant '" + enchant.getId() + "' threw an exception on hit: "
                    + ex.getMessage());
        }
    }
}

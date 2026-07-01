package com.xen.customenchants;

import com.xen.customenchants.command.CustomEnchantCommand;
import com.xen.customenchants.expansion.CustomEnchantsExpansion;
import com.xen.customenchants.listener.CombatListener;
import com.xen.customenchants.manager.EnchantRegistry;
import com.xen.customenchants.manager.ItemLoreManager;
import org.bukkit.plugin.java.JavaPlugin;
//boring customenchants plugin by [me] u gotta know me
public final class CustomEnchants extends JavaPlugin {

    private EnchantRegistry enchantRegistry;
    private ItemLoreManager loreManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.enchantRegistry = new EnchantRegistry();
        this.loreManager = new ItemLoreManager(enchantRegistry);

        getServer().getPluginManager().registerEvents(
                new CombatListener(this, enchantRegistry), this
        );

        CustomEnchantCommand commandExecutor = new CustomEnchantCommand(this, enchantRegistry, loreManager);
        getCommand("customenchant").setExecutor(commandExecutor);
        getCommand("customenchant").setTabCompleter(commandExecutor);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new CustomEnchantsExpansion(this, enchantRegistry).register();
            getLogger().info("Hooked into PlaceholderAPI.");
        } else {
            getLogger().warning("PlaceholderAPI not found - placeholders will not be available.");
        }

        getLogger().info("CustomEnchants enabled with " + enchantRegistry.getAll().size() + " enchant(s) registered.");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomEnchants disabled.");
    }

    public EnchantRegistry getEnchantRegistry() {
        return enchantRegistry;
    }
}

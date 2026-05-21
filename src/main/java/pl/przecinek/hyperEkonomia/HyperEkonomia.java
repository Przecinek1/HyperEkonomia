package pl.przecinek.hyperEkonomia;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import pl.przecinek.hyperEkonomia.commands.EkonomiaCommand;
import pl.przecinek.hyperEkonomia.listeners.BlockBreakListener;
import pl.przecinek.hyperEkonomia.manager.BossBarManager;
import pl.przecinek.hyperEkonomia.manager.ConfigManager;
import pl.przecinek.hyperEkonomia.manager.EconomyManager;

public final class HyperEkonomia extends JavaPlugin {

    private ConfigManager configManager;
    private EconomyManager economyManager;
    private BossBarManager bossBarManager;

    @Override
    public void onEnable() {
        economyManager = new EconomyManager();
        if (!economyManager.setupEconomy()) {
            getLogger().severe(String.format("[%s] - Nie znaleziono pluginu Vault! Wylaczanie pluginu.", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        configManager = new ConfigManager(this);
        bossBarManager = new BossBarManager(this, configManager);

        Bukkit.getPluginManager().registerEvents(new BlockBreakListener(configManager, economyManager, bossBarManager), this);
        
        EkonomiaCommand command = new EkonomiaCommand(configManager);
        getCommand("hyperekonomia").setExecutor(command);
        getCommand("hyperekonomia").setTabCompleter(command);
        
        getLogger().info("Plugin HyperEkonomia zostal wlaczony!");
    }

    @Override
    public void onDisable() {
        if (bossBarManager != null) {
            bossBarManager.removeAll();
        }
        getLogger().info("Plugin HyperEkonomia zostal wylaczony!");
    }
}

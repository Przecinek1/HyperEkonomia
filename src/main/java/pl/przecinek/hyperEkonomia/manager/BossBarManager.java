package pl.przecinek.hyperEkonomia.manager;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import pl.przecinek.hyperEkonomia.HyperEkonomia;
import pl.przecinek.hyperEkonomia.utils.ColorUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {

    private final HyperEkonomia plugin;
    private final ConfigManager configManager;

    private final Map<UUID, BossBar> playerBars = new HashMap<>();
    private final Map<UUID, Double> sessionEarnings = new HashMap<>();
    private final Map<UUID, Integer> timeRemaining = new HashMap<>();

    public BossBarManager(HyperEkonomia plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        startTask();
    }

    public void addEarning(Player player, double amount) {
        if (!configManager.isBossBarEnabled()) return;

        UUID uuid = player.getUniqueId();
        sessionEarnings.put(uuid, sessionEarnings.getOrDefault(uuid, 0.0) + amount);
        timeRemaining.put(uuid, configManager.getBossBarDuration() / 20); // ticks to seconds

        if (!playerBars.containsKey(uuid)) {
            BarColor color;
            try {
                color = BarColor.valueOf(configManager.getBossBarColor().toUpperCase());
            } catch (Exception e) {
                color = BarColor.GREEN;
            }

            BarStyle style;
            try {
                style = BarStyle.valueOf(configManager.getBossBarStyle().toUpperCase());
            } catch (Exception e) {
                style = BarStyle.SOLID;
            }

            BossBar bar = Bukkit.createBossBar("", color, style);
            bar.addPlayer(player);
            playerBars.put(uuid, bar);
            updateBar(uuid, sessionEarnings.get(uuid));
        }
    }

    private void updateBar(UUID uuid, double money) {
        BossBar bar = playerBars.get(uuid);
        if (bar != null) {
            String title = configManager.getBossBarTitle().replace("{MONEY}", String.format("%.2f", money));
            bar.setTitle(ColorUtil.fixColor(title));
        }
    }

    private void startTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : new HashMap<>(timeRemaining).keySet()) {
                    int time = timeRemaining.get(uuid) - 1;
                    if (time <= 0) {
                        BossBar bar = playerBars.remove(uuid);
                        if (bar != null) {
                            bar.removeAll();
                        }
                        timeRemaining.remove(uuid);
                        sessionEarnings.remove(uuid);
                    } else {
                        timeRemaining.put(uuid, time);
                        double money = sessionEarnings.getOrDefault(uuid, 0.0);
                        updateBar(uuid, money);
                        sessionEarnings.put(uuid, 0.0); // Reset for next second
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    public void removeAll() {
        for (BossBar bar : playerBars.values()) {
            bar.removeAll();
        }
        playerBars.clear();
        sessionEarnings.clear();
        timeRemaining.clear();
    }
}

package pl.przecinek.hyperEkonomia.manager;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import pl.przecinek.hyperEkonomia.HyperEkonomia;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final HyperEkonomia plugin;
    private FileConfiguration config;

    private boolean bossBarEnabled;
    private String bossBarTitle;
    private String bossBarColor;
    private String bossBarStyle;
    private int bossBarDuration;


    private final Map<Material, Map<Integer, Double>> blocks = new HashMap<>();

    public ConfigManager(HyperEkonomia plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        load();
    }

    public void load() {
        plugin.reloadConfig();
        config = plugin.getConfig();

        bossBarEnabled = config.getBoolean("bossbar.enabled", true);
        bossBarTitle = config.getString("bossbar.title", "&aZarobki: &2{MONEY}$/s");
        bossBarColor = config.getString("bossbar.color", "GREEN");
        bossBarStyle = config.getString("bossbar.style", "SOLID");
        bossBarDuration = config.getInt("bossbar.duration", 40);

        blocks.clear();
        ConfigurationSection blocksSection = config.getConfigurationSection("blocks");
        if (blocksSection != null) {
            for (String matName : blocksSection.getKeys(false)) {
                try {
                    Material material = Material.valueOf(matName.toUpperCase());
                    Map<Integer, Double> levelMap = new HashMap<>();
                    
                    if (blocksSection.contains(matName + ".base")) {
                        levelMap.put(0, blocksSection.getDouble(matName + ".base"));
                    }
                    
                    ConfigurationSection fortuneSection = blocksSection.getConfigurationSection(matName + ".fortune");
                    if (fortuneSection != null) {
                        for (String levelStr : fortuneSection.getKeys(false)) {
                            int level = Integer.parseInt(levelStr);
                            double money = fortuneSection.getDouble(levelStr);
                            levelMap.put(level, money);
                        }
                    }
                    blocks.put(material, levelMap);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        config.set("blocks", null);
        for (Map.Entry<Material, Map<Integer, Double>> entry : blocks.entrySet()) {
            String matName = entry.getKey().name();
            Map<Integer, Double> levelMap = entry.getValue();
            
            if (levelMap.containsKey(0)) {
                config.set("blocks." + matName + ".base", levelMap.get(0));
            }
            
            for (Map.Entry<Integer, Double> fortuneEntry : levelMap.entrySet()) {
                if (fortuneEntry.getKey() > 0) {
                    config.set("blocks." + matName + ".fortune." + fortuneEntry.getKey(), fortuneEntry.getValue());
                }
            }
        }
        plugin.saveConfig();
    }

    public void addBlock(Material material, double baseMoney) {
        Map<Integer, Double> levelMap = blocks.computeIfAbsent(material, k -> new HashMap<>());
        levelMap.put(0, baseMoney);
        save();
    }

    public void addFortune(Material material, int level, double money) {
        Map<Integer, Double> levelMap = blocks.computeIfAbsent(material, k -> new HashMap<>());
        levelMap.put(level, money);
        save();
    }

    public void removeBlock(Material material) {
        blocks.remove(material);
        save();
    }

    public Double getMoney(Material material, int fortuneLevel) {
        Map<Integer, Double> levelMap = blocks.get(material);
        if (levelMap == null) return null;
        
        if (fortuneLevel > 0 && levelMap.containsKey(fortuneLevel)) {
            return levelMap.get(fortuneLevel);
        }
        return levelMap.get(0);
    }

    public Map<Material, Map<Integer, Double>> getBlocks() {
        return blocks;
    }

    public boolean isBossBarEnabled() {
        return bossBarEnabled;
    }

    public String getBossBarTitle() {
        return bossBarTitle;
    }

    public String getBossBarColor() {
        return bossBarColor;
    }

    public String getBossBarStyle() {
        return bossBarStyle;
    }

    public int getBossBarDuration() {
        return bossBarDuration;
    }
}

package pl.przecinek.hyperEkonomia.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import pl.przecinek.hyperEkonomia.manager.BossBarManager;
import pl.przecinek.hyperEkonomia.manager.ConfigManager;
import pl.przecinek.hyperEkonomia.manager.EconomyManager;

public class BlockBreakListener implements Listener {

    private final ConfigManager configManager;
    private final EconomyManager economyManager;
    private final BossBarManager bossBarManager;

    public BlockBreakListener(ConfigManager configManager, EconomyManager economyManager, BossBarManager bossBarManager) {
        this.configManager = configManager;
        this.economyManager = economyManager;
        this.bossBarManager = bossBarManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material material = block.getType();

        if (!configManager.getBlocks().containsKey(material)) {
            return;
        }

        int fortuneLevel = 0;
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand != null && itemInHand.hasItemMeta() && itemInHand.getItemMeta().hasEnchant(Enchantment.LOOT_BONUS_BLOCKS)) {
            fortuneLevel = itemInHand.getItemMeta().getEnchantLevel(Enchantment.LOOT_BONUS_BLOCKS);
        }

        Double money = configManager.getMoney(material, fortuneLevel);
        if (money != null && money > 0) {
            economyManager.addMoney(player, money);
            bossBarManager.addEarning(player, money);
        }
    }
}

package pl.przecinek.hyperEkonomia.commands;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import pl.przecinek.hyperEkonomia.manager.ConfigManager;
import pl.przecinek.hyperEkonomia.utils.ColorUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EkonomiaCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final List<String> blocks;

    public EkonomiaCommand(ConfigManager configManager) {
        this.configManager = configManager;
        this.blocks = Arrays.stream(Material.values())
                .filter(Material::isBlock)
                .map(Material::name)
                .collect(Collectors.toList());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hyperekonomia.admin")) {
            sender.sendMessage(ColorUtil.fixColor("&cBrak uprawnień."));
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        String action = args[0].toLowerCase();

        if (action.equals("add")) {
            if (args.length < 3) {
                sendUsage(sender);
                return true;
            }
            Material material = Material.getMaterial(args[1].toUpperCase());
            if (material == null || !material.isBlock()) {
                sender.sendMessage(ColorUtil.fixColor("&cNieprawidłowy blok!"));
                return true;
            }
            try {
                double money = Double.parseDouble(args[2]);
                configManager.addBlock(material, money);
                sender.sendMessage(ColorUtil.fixColor("&aDodano przedmiot do &2listy!"));
            } catch (NumberFormatException e) {
                sender.sendMessage(ColorUtil.fixColor("&cPodana wartość nie jest liczbą!"));
            }
            return true;
        } else if (action.equals("remove")) {
            if (args.length < 2) {
                sendUsage(sender);
                return true;
            }
            Material material = Material.getMaterial(args[1].toUpperCase());
            if (material == null || !material.isBlock()) {
                sender.sendMessage(ColorUtil.fixColor("&cNieprawidłowy blok!"));
                return true;
            }
            configManager.removeBlock(material);
            sender.sendMessage(ColorUtil.fixColor("&cUsunięto przedmiot z &4listy!"));
            return true;
        } else if (action.equals("fortune")) {
            if (args.length < 4) {
                sendUsage(sender);
                return true;
            }
            Material material = Material.getMaterial(args[1].toUpperCase());
            if (material == null || !material.isBlock()) {
                sender.sendMessage(ColorUtil.fixColor("&cNieprawidłowy blok!"));
                return true;
            }
            try {
                int level = Integer.parseInt(args[2]);
                double money = Double.parseDouble(args[3]);
                configManager.addFortune(material, level, money);
                sender.sendMessage(ColorUtil.fixColor("&aZaktualizowano fortune dla przedmiotu!"));
            } catch (NumberFormatException e) {
                sender.sendMessage(ColorUtil.fixColor("&cPodana wartość nie jest poprawną liczbą!"));
            }
            return true;
        }

        sendUsage(sender);
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(ColorUtil.fixColor("&fPoprawne użycie: &b/HyperEkonomia [add/remove/fortune] [blok] [kasa/level] [kasa]"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hyperekonomia.admin")) {
            return new ArrayList<>();
        }

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> actions = Arrays.asList("add", "remove", "fortune");
            for (String action : actions) {
                if (action.startsWith(args[0].toLowerCase())) {
                    completions.add(action);
                }
            }
        } else if (args.length == 2) {
            String prefix = args[1].toUpperCase();
            for (String block : blocks) {
                if (block.startsWith(prefix)) {
                    completions.add(block);
                }
            }
        } else if (args.length == 3) {
            String action = args[0].toLowerCase();
            if (action.equals("add")) {
                completions.addAll(Arrays.asList("0.10", "0.30", "0.50", "1.0", "5.0"));
            } else if (action.equals("fortune")) {
                completions.addAll(Arrays.asList("1", "2", "3", "4", "5"));
            }
        } else if (args.length == 4) {
            String action = args[0].toLowerCase();
            if (action.equals("fortune")) {
                completions.addAll(Arrays.asList("0.15", "0.35", "0.60", "1.50", "5.50"));
            }
        }

        return completions;
    }
}

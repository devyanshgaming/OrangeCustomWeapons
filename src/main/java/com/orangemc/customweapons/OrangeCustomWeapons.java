
package com.orangemc.customweapons;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class OrangeCustomWeapons extends JavaPlugin {

    private WeaponManager weaponManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        weaponManager = new WeaponManager(
                this,
                new NamespacedKey(this, "crimson_riftblade")
        );

        getServer().getPluginManager().registerEvents(
                new AbilityListener(this, weaponManager), this
        );

        getLogger().info("OrangeCustomWeapons enabled!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!command.getName().equalsIgnoreCase("ocw")) {
            return false;
        }

        if (!sender.hasPermission("orangecustomweapons.admin")) {
            sender.sendMessage(color("&cYou don't have permission."));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(color("&aConfiguration reloaded!"));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("info")) {
            sender.sendMessage(color("&c&lCrimson Riftblade"));
            sender.sendMessage(color("&7Normal attack: &c10 HP"));
            sender.sendMessage(color("&7Rift Slash: &c8 HP"));
            sender.sendMessage(color("&7Blood Nova: &c10 HP"));
            sender.sendMessage(color("&7Crimson Hunger: &c4 HP healing"));
            return true;
        }

        if (args.length == 3
                && args[0].equalsIgnoreCase("give")
                && args[2].equalsIgnoreCase("riftblade")) {

            Player target = getServer().getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(color("&cPlayer is not online."));
                return true;
            }

            target.getInventory().addItem(weaponManager.createRiftblade());

            target.sendMessage(color("&c&lYou received the Crimson Riftblade!"));
            sender.sendMessage(color("&aCrimson Riftblade given to " + target.getName()));
            return true;
        }

        sender.sendMessage(color("&eUsage: /ocw give <player> riftblade"));
        return true;
    }

    public static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}

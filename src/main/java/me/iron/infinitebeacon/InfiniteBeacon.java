package me.iron.infinitebeacon;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class InfiniteBeacon extends JavaPlugin {

    private BeaconManager beaconManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        beaconManager = new BeaconManager(this);
        beaconManager.startTask();

        getLogger().info("InfiniteBeacon enabled (1.21.11)");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("ibeacon")) {

            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                sender.sendMessage("§aConfig reloaded.");
                return true;
            }

            sender.sendMessage("§e/ibeacon reload");
            return true;
        }

        return false;
    }
}
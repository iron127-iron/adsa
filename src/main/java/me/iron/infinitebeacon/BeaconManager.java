package me.iron.infinitebeacon;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Beacon;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class BeaconManager {

    private final JavaPlugin plugin;

    public BeaconManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void startTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::updateBeacons, 20L, 40L);
    }

    private void updateBeacons() {

        int rangePerLayer = plugin.getConfig().getInt("range-per-layer", 10);
        int amplifierEvery = plugin.getConfig().getInt("amplifier-every-x-layers", 5);
        int scanRadius = plugin.getConfig().getInt("beacon-search-radius", 100);

        for (World world : Bukkit.getWorlds()) {

            for (Player player : world.getPlayers()) {

                int px = player.getLocation().getBlockX();
                int py = player.getLocation().getBlockY();
                int pz = player.getLocation().getBlockZ();

                for (int x = -scanRadius; x <= scanRadius; x++) {
                    for (int y = -scanRadius; y <= scanRadius; y++) {
                        for (int z = -scanRadius; z <= scanRadius; z++) {

                            Block block = world.getBlockAt(px + x, py + y, pz + z);

                            if (block.getType() != Material.BEACON)
                                continue;

                            Beacon beacon = (Beacon) block.getState();

                            int layers = calculateLayers(block);

                            if (layers <= 0)
                                continue;

                            int range = layers * rangePerLayer;

                            if (player.getLocation().distance(block.getLocation()) > range)
                                continue;

                            // ✅ 1.21.11 正確 API
                            PotionEffect primaryEffect = beacon.getPrimaryEffect();
                            PotionEffect secondaryEffect = beacon.getSecondaryEffect();

                            PotionEffectType primary = primaryEffect != null ? primaryEffect.getType() : null;
                            PotionEffectType secondary = secondaryEffect != null ? secondaryEffect.getType() : null;

                            if (primary != null) {
                                int amplifier = Math.max(0, layers / amplifierEvery);

                                player.addPotionEffect(new PotionEffect(
                                        primary,
                                        120,
                                        amplifier,
                                        true,
                                        true,
                                        true));
                            }

                            if (secondary != null) {
                                player.addPotionEffect(new PotionEffect(
                                        secondary,
                                        120,
                                        0,
                                        true,
                                        true,
                                        true));
                            }
                        }
                    }
                }
            }
        }
    }

    private int calculateLayers(Block beaconBlock) {

        int layers = 0;

        for (int layer = 1; layer <= 9999; layer++) {

            int y = beaconBlock.getY() - layer;

            if (y < beaconBlock.getWorld().getMinHeight())
                break;

            boolean valid = true;

            for (int x = -layer; x <= layer; x++) {
                for (int z = -layer; z <= layer; z++) {

                    Material type = beaconBlock.getWorld()
                            .getBlockAt(
                                    beaconBlock.getX() + x,
                                    y,
                                    beaconBlock.getZ() + z)
                            .getType();

                    if (type != Material.IRON_BLOCK &&
                            type != Material.GOLD_BLOCK &&
                            type != Material.DIAMOND_BLOCK &&
                            type != Material.EMERALD_BLOCK &&
                            type != Material.NETHERITE_BLOCK) {

                        valid = false;
                        break;
                    }
                }

                if (!valid)
                    break;
            }

            if (!valid)
                break;

            layers++;
        }

        return layers;
    }
}
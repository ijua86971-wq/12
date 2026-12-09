package com.uij100.baseplugin;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public final class StructurePlacer {

    private static final int BLOCKS_PER_TICK = 4000;

    private final BasePlugin plugin;
    private final StructureData data;
    private BukkitTask currentTask;
    private boolean running = false;

    public StructurePlacer(BasePlugin plugin, StructureData data) {
        this.plugin = plugin;
        this.data = data;
    }

    public boolean isRunning() {
        return running;
    }

    public void cancel() {
        if (currentTask != null) {
            currentTask.cancel();
            currentTask = null;
        }
        running = false;
    }

    public void place(Location origin, Player notify) {
        if (running) return;
        running = true;

        final World world = origin.getWorld();
        final int ox = origin.getBlockX();
        final int oy = origin.getBlockY();
        final int oz = origin.getBlockZ();
        final List<StructureData.BlockEntry> blocks = data.blocks;
        final List<BlockData> palette = data.palette;
        final int total = blocks.size();

        currentTask = new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int end = Math.min(index + BLOCKS_PER_TICK, total);
                for (; index < end; index++) {
                    StructureData.BlockEntry e = blocks.get(index);
                    BlockData bd = palette.get(e.paletteIndex);
                    if (bd == null) continue;
                    Block block = world.getBlockAt(ox + e.x, oy + e.y, oz + e.z);
                    block.setBlockData(bd, false);
                }

                if (index >= total) {
                    running = false;
                    currentTask = null;
                    if (notify != null && notify.isOnline()) {
                        notify.sendMessage("§aDark Goth Castle build complete! (" + total + " blocks)");
                    }
                    cancel();
                } else if (notify != null && notify.isOnline() && index % (BLOCKS_PER_TICK * 10) < BLOCKS_PER_TICK) {
                    int pct = (int) ((index * 100L) / total);
                    notify.sendMessage("§7Building... " + pct + "%");
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    public void destroy(Location origin, Player notify) {
        if (running) return;
        running = true;

        final World world = origin.getWorld();
        final int ox = origin.getBlockX();
        final int oy = origin.getBlockY();
        final int oz = origin.getBlockZ();
        final List<StructureData.BlockEntry> blocks = data.blocks;
        final int total = blocks.size();
        final BlockData air = org.bukkit.Bukkit.createBlockData("minecraft:air");

        currentTask = new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int end = Math.min(index + BLOCKS_PER_TICK, total);
                for (; index < end; index++) {
                    StructureData.BlockEntry e = blocks.get(index);
                    Block block = world.getBlockAt(ox + e.x, oy + e.y, oz + e.z);
                    block.setBlockData(air, false);
                }

                if (index >= total) {
                    running = false;
                    currentTask = null;
                    if (notify != null && notify.isOnline()) {
                        notify.sendMessage("§aDark Goth Castle destroyed.");
                    }
                    cancel();
                } else if (notify != null && notify.isOnline() && index % (BLOCKS_PER_TICK * 10) < BLOCKS_PER_TICK) {
                    int pct = (int) ((index * 100L) / total);
                    notify.sendMessage("§7Destroying... " + pct + "%");
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}

package com.uij100.baseplugin;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class BasePlugin extends JavaPlugin {

    private static final String ALLOWED_PLAYER = "Uij100";

    private StructureData structureData;
    private StructurePlacer placer;
    private Location lastOrigin;

    @Override
    public void onEnable() {
        getLogger().info("Loading Dark Goth Castle structure...");
        try {
            structureData = StructureData.loadFromResource(this, "darkgothcastle.bin");
            getLogger().info("Loaded structure: " + structureData.sizeX + "x" + structureData.sizeY + "x" + structureData.sizeZ
                    + " with " + structureData.blocks.size() + " blocks.");
        } catch (Exception e) {
            getLogger().severe("Failed to load structure data!");
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        placer = new StructurePlacer(this, structureData);
        getLogger().info("BasePlugin enabled. Only player '" + ALLOWED_PLAYER + "' can use /base and /desbase.");
    }

    @Override
    public void onDisable() {
        if (placer != null) {
            placer.cancel();
        }
        getLogger().info("BasePlugin disabled.");
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (!player.getName().equals(ALLOWED_PLAYER)) {
            player.sendMessage("§cYou are not allowed to use this command.");
            return true;
        }

        String name = command.getName().toLowerCase();
        if (name.equals("base")) {
            handleBase(player);
            return true;
        } else if (name.equals("desbase")) {
            handleDesbase(player);
            return true;
        }
        return false;
    }

    private void handleBase(Player player) {
        if (placer.isRunning()) {
            player.sendMessage("§cA build or destroy operation is already running. Please wait.");
            return;
        }

        Location loc = player.getLocation();
        int originX = loc.getBlockX() - (structureData.sizeX / 2);
        int originY = loc.getBlockY();
        int originZ = loc.getBlockZ() - (structureData.sizeZ / 2);

        lastOrigin = new Location(loc.getWorld(), originX, originY, originZ);

        player.sendMessage("§aStarting to build Dark Goth Castle at your location...");
        player.sendMessage("§7Size: " + structureData.sizeX + "x" + structureData.sizeY + "x" + structureData.sizeZ
                + " (" + structureData.blocks.size() + " blocks). This may take a while.");

        placer.place(lastOrigin, player);
    }

    private void handleDesbase(Player player) {
        if (placer.isRunning()) {
            player.sendMessage("§cA build or destroy operation is already running. Please wait.");
            return;
        }

        if (lastOrigin == null || lastOrigin.getWorld() == null) {
            player.sendMessage("§cNo base has been built yet (or the world is unloaded).");
            return;
        }

        if (!lastOrigin.getWorld().equals(player.getWorld())) {
            player.sendMessage("§cYou must be in the same world where the base was built.");
            return;
        }

        player.sendMessage("§cDestroying the Dark Goth Castle...");
        placer.destroy(lastOrigin, player);
    }
}

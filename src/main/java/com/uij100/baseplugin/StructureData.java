package com.uij100.baseplugin;

import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class StructureData {

    public final int sizeX;
    public final int sizeY;
    public final int sizeZ;
    public final List<BlockData> palette;
    public final List<BlockEntry> blocks;

    public static final class BlockEntry {
        public final int x;
        public final int y;
        public final int z;
        public final int paletteIndex;

        public BlockEntry(int x, int y, int z, int paletteIndex) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.paletteIndex = paletteIndex;
        }
    }

    private StructureData(int sizeX, int sizeY, int sizeZ, List<BlockData> palette, List<BlockEntry> blocks) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.palette = palette;
        this.blocks = blocks;
    }

    public static StructureData loadFromResource(JavaPlugin plugin, String resourceName) throws IOException {
        try (InputStream is = plugin.getResource(resourceName)) {
            if (is == null) {
                throw new IOException("Resource not found: " + resourceName);
            }
            return load(is);
        }
    }

    public static StructureData load(InputStream input) throws IOException {
        DataInputStream in = new DataInputStream(input);

        byte[] magic = new byte[4];
        in.readFully(magic);
        if (magic[0] != 'D' || magic[1] != 'G' || magic[2] != 'C' || magic[3] != 'S') {
            throw new IOException("Invalid structure file magic");
        }

        int version = Short.toUnsignedInt(in.readShort());
        if (version != 1) {
            throw new IOException("Unsupported structure version: " + version);
        }

        int sizeX = Short.toUnsignedInt(in.readShort());
        int sizeY = Short.toUnsignedInt(in.readShort());
        int sizeZ = Short.toUnsignedInt(in.readShort());
        int paletteCount = Short.toUnsignedInt(in.readShort());
        int blockCount = in.readInt();

        List<BlockData> palette = new ArrayList<>(paletteCount);
        for (int i = 0; i < paletteCount; i++) {
            int nameLen = Short.toUnsignedInt(in.readShort());
            byte[] nameBytes = new byte[nameLen];
            in.readFully(nameBytes);
            String name = new String(nameBytes, StandardCharsets.UTF_8);

            int propsLen = Short.toUnsignedInt(in.readShort());
            byte[] propsBytes = new byte[propsLen];
            in.readFully(propsBytes);
            String propsJson = new String(propsBytes, StandardCharsets.UTF_8);

            String blockDataString = name;
            if (propsJson != null && !propsJson.equals("{}") && propsJson.length() > 2) {
                String inner = propsJson.substring(1, propsJson.length() - 1);
                if (!inner.isEmpty()) {
                    StringBuilder sb = new StringBuilder(name).append('[');
                    String[] pairs = inner.split(",");
                    for (int p = 0; p < pairs.length; p++) {
                        String pair = pairs[p].trim();
                        int colon = pair.indexOf(':');
                        if (colon > 0) {
                            String k = pair.substring(0, colon).replace("\"", "").trim();
                            String v = pair.substring(colon + 1).replace("\"", "").trim();
                            if (p > 0) sb.append(',');
                            sb.append(k).append('=').append(v);
                        }
                    }
                    sb.append(']');
                    blockDataString = sb.toString();
                }
            }

            try {
                BlockData data = Bukkit.createBlockData(blockDataString);
                palette.add(data);
            } catch (IllegalArgumentException e) {
                System.err.println("[BasePlugin] Failed to parse BlockData '" + blockDataString + "': " + e.getMessage());
                palette.add(Bukkit.createBlockData("minecraft:air"));
            }
        }

        List<BlockEntry> blocks = new ArrayList<>(blockCount);
        for (int i = 0; i < blockCount; i++) {
            int x = in.readUnsignedByte();
            int y = in.readUnsignedByte();
            int z = in.readUnsignedByte();
            int idx = in.readUnsignedByte();
            blocks.add(new BlockEntry(x, y, z, idx));
        }

        return new StructureData(sizeX, sizeY, sizeZ, palette, blocks);
    }
}

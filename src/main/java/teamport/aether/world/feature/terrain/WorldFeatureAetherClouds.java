package teamport.aether.world.feature.terrain;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.WorldFeature;
import net.minecraft.core.world.generate.feature.WorldFeatureInterface;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jspecify.annotations.NonNull;

import java.util.Random;

public class WorldFeatureAetherClouds extends WorldFeature implements WorldFeatureInterface {
    private final int numBlocks;
    private final Block<?> blockToPlace;
    boolean isFlat;

    public WorldFeatureAetherClouds(Block<?> blockToPlace, int numBlocks, boolean isFlat) {
        this.numBlocks = numBlocks;
        this.blockToPlace = blockToPlace;
        this.isFlat = isFlat;
    }

    @Override
    public boolean place(@NonNull World world, @NonNull Random random, @NonNull TilePosc tilePosc) {
        return this.place(world, random, tilePosc.x(), tilePosc.y(), tilePosc.z());
    }

    public boolean place(World world, @NonNull Random random, int x, int y, int z) {
        return place(world, random, x, y, z, false);
    }

    public boolean place(World world, Random random, int x, int y, int z, boolean populatedChunksOnly) {
//        ChunkPos lastChunk = null;
//        boolean writable = true;
        int xOffset = random.nextInt(3) - 1;
        int zOffset = random.nextInt(3) - 1;
        for (int block = 0; block < numBlocks; block++) {
            x += random.nextInt(3) - 1 + xOffset;
            z += random.nextInt(3) - 1 + zOffset;
            if (random.nextInt(10) == 0) {
                y += random.nextInt(3) - 1;
            }
            int xBound = isFlat ? 9 : 2 + random.nextInt(4) + x;
            int zBound = isFlat ? 9 : 2 + random.nextInt(4) + z;
            for (int x1 = x; x1 < xBound; x1++) {
                for (int z1 = z; z1 < zBound; z1++) {
//                    if (populatedChunksOnly) {
//                        int cx = Math.floorDiv(x1, 16);
//                        int cz = Math.floorDiv(z1, 16);
//                        if (lastChunk == null || cx != lastChunk.x || cz != lastChunk.z) {
//                            lastChunk = new ChunkPos(cx, cz);
//                            writable = world.isChunkLoaded(lastChunk) && world.getChunk(lastChunk).isTerrainPopulated;
//                        }
//                    }
                    for (int y1 = y; y1 < y + 2; y1++) {
                        int distance = isFlat ? 12 : 4 + random.nextInt(2);
                        TilePos tilePos = new TilePos(x1, y1, z1);
                        if (
//                            writable &&
                            Math.abs(x1 - x) + Math.abs(y1 - y) + Math.abs(z1 - z) < distance && world.getBlockType(tilePos) == Blocks.AIR) {
                            world.setBlockType(tilePos, blockToPlace);
                        }
                    }
                }
            }
        }

        return true;
    }
}

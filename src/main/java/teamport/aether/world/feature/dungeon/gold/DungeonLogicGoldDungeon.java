package teamport.aether.world.feature.dungeon.gold;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import org.jspecify.annotations.NonNull;
import teamport.aether.world.feature.util.WorldFeaturePoint;
import teamport.aether.world.feature.util.map.DungeonLogic;

import java.util.Random;

public class DungeonLogicGoldDungeon extends DungeonLogic {
    protected Direction direction;

    public DungeonLogicGoldDungeon(int dimensionID, int id, long seed) {
        super(dimensionID, id, seed);
    }

    private int horizontalIndex(Direction dir) {
        for (int i = 0; i < Direction.horizontal.length; i++) {
            if (Direction.horizontal[i] == dir) return i;
        }
        return 0;
    }

    @Override
    protected boolean generationAreaReady(World world) {
        // The rotated entrance reaches 40 blocks. Include the island and vegetation.
        WorldFeaturePoint min = position.copy().add(-48, 0, -48);
        WorldFeaturePoint max = position.copy().add(48, 0, 48);
        return populatedChunks(world, min, max);
    }

    @Override
    protected boolean placeDungeon(World world, Random random) {
        return new WorldFeatureAetherGoldDungeon(horizontalIndex(direction)).generate(this, world, this.seed, position.getX(), position.getY(), position.getZ());
    }

    @Override
    protected boolean canPlaceDungeon(World world) {
        return new WorldFeatureAetherGoldDungeon(horizontalIndex(direction)).canPlace(world, position.getX(), position.getY(), position.getZ());
    }

    @Override
    public CompoundTag saveStructureData(@NonNull CompoundTag data) {
        data.putInt("direction", direction.id);
        return super.saveStructureData(data);
    }

    @Override
    public void loadStructureData(@NonNull CompoundTag data) {
        direction = Direction.fromId(data.getInteger("direction"));
        super.loadStructureData(data);
    }
}

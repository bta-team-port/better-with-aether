package teamport.aether.world.feature.util.map;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.ObjectObjectMutablePair;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.TilePos;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import teamport.aether.AetherGlobals;
import teamport.aether.block.dungeon.BlockLogicDungeonDoor;
import teamport.aether.block.dungeon.BlockLogicLocked;
import teamport.aether.block.dungeon.BlockLogicTrapped;
import teamport.aether.entity.boss.EnemyBoss;
import teamport.aether.helper.ParticleMaker;
import teamport.aether.world.AetherDimension;
import teamport.aether.world.feature.util.WorldFeatureBlock;
import teamport.aether.world.feature.util.WorldFeaturePoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static teamport.aether.world.feature.util.WorldFeatureComponent.iterate3d;

public abstract class DungeonLogic {

    // <base data>
    public static final int SCHEMA_VERSION = 1;

    private boolean generated = false;
    public final int id;
    public final long seed;

    protected WorldFeaturePoint position;
    protected boolean markedRemoved = false;

    private int dimensionID;
    // </base data>

    protected DungeonLogic(int dimensionID, int id, long seed) {
        this.id = id;
        this.seed = seed;
        this.dimensionID = dimensionID;
    }

    protected void setPosition(WorldFeaturePoint position) {
        this.position = position;
    }

    public WorldFeaturePoint getPosition() {
        return this.position.copy();
    }

    public int getDimensionID() {
        return dimensionID;
    }

    protected CompoundTag save(CompoundTag data) {
        this.saveStructureData(data);
        data.putBoolean("hasGenerated", this.generated);
        data.putCompound("position", this.position.toCompoundTag());
        data.putInt("SCHEMA_VERSION", SCHEMA_VERSION);
        return data;
    }

    protected void load(CompoundTag data) {
        loadStructureData(data);
        generated = data.getBoolean("hasGenerated");
        position = WorldFeaturePoint.fromCompoundTag(data.getCompound("position"));

        if (data.getInteger("SCHEMA_VERSION") == 0) {
            generated = true;
            dimensionID = AetherDimension.getAether().id;
        }
    }

    // <structure data>
    @Nullable
    protected Pair<WorldFeaturePoint, WorldFeaturePoint> clearArea;

    protected boolean entranceLocked = false;

    protected List<WorldFeatureBlock> entranceDoor = new ArrayList<>();
    protected List<WorldFeaturePoint> treasureDoor = new ArrayList<>();

    protected int doorReplacementID = 0;
    protected int doorReplacementMeta = 0;
    // </structure data>

    public void setClearArea(@NonNull Pair<WorldFeaturePoint, WorldFeaturePoint> clearArea) {
        this.setClearArea(clearArea.first(), clearArea.second());
    }

    public void setClearArea(@NonNull WorldFeaturePoint p1, @NonNull WorldFeaturePoint p2) {
        WorldFeaturePoint lowest = WorldFeaturePoint.wfp(Math.min(p1.getX(), p2.getX()), Math.min(p1.getY(), p2.getY()), Math.min(p1.getZ(), p2.getZ()));
        WorldFeaturePoint highest = WorldFeaturePoint.wfp(Math.max(p1.getX(), p2.getX()), Math.max(p1.getY(), p2.getY()), Math.max(p1.getZ(), p2.getZ()));
        this.clearArea = new ObjectObjectMutablePair<>(lowest, highest);
    }

    public void setTreasureDoor(List<WorldFeaturePoint> doorBlocks) {
        this.treasureDoor.addAll(doorBlocks);
    }

    public void setEntranceDoor(List<WorldFeatureBlock> entranceDoor) {
        this.entranceDoor.addAll(entranceDoor);
    }

    public <T extends Entity & EnemyBoss> void notifyBossDead(@NonNull T boss) {
        onDungeonRemoved(boss.world);
    }

    public void lock(World world) {
        if (entranceDoor == null) return;
        entranceLocked = true;
        for (WorldFeatureBlock block : entranceDoor) {
            world.playSoundEffect(null, SoundCategory.ENTITY_SOUNDS, block.getX(), block.getY(), block.getZ(), "random.door_open", 0.025f, 0.5f);
            block.place(world);
        }
    }

    public void unlock(World world) {
        entranceLocked = false;
        if (entranceDoor == null) return;
        for (WorldFeatureBlock block : entranceDoor) {
            world.playSoundEffect(null, SoundCategory.ENTITY_SOUNDS, block.getX(), block.getY(), block.getZ(), "random.door_open", 0.025f, 0.5f);
            world.setBlockTypeNotify(new TilePos(block.getX(), block.getY(), block.getZ()), Blocks.AIR);
        }
    }

    protected abstract boolean placeDungeon(World world, Random random);

    protected abstract boolean canPlaceDungeon(World world);

    protected boolean generationAreaReady(World world) {
        return true;
    }

    protected final boolean populatedChunks(World world, WorldFeaturePoint a, WorldFeaturePoint b) {
        int minX = Math.floorDiv(Math.min(a.getX(), b.getX()), 16);
        int maxX = Math.floorDiv(Math.max(a.getX(), b.getX()), 16);
        int minZ = Math.floorDiv(Math.min(a.getZ(), b.getZ()), 16);
        int maxZ = Math.floorDiv(Math.max(a.getZ(), b.getZ()), 16);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                ChunkPos pos = new ChunkPos(x, z);
                if (!world.isChunkLoaded(pos) || !world.getChunk(pos).isTerrainPopulated) return false;
            }
        }
        return true;
    }

    private boolean reportedWaiting;

    protected boolean generate(World world) {
        if (generated || markedRemoved) return false;
        if (!generationAreaReady(world)) {
            if (!reportedWaiting) {
                AetherGlobals.LOGGER.info("[DungeonFix] Waiting for chunks: {} at {}", getClass().getSimpleName(), position);
                reportedWaiting = true;
            }
            return false;
        }
        if (!canPlaceDungeon(world)) {
            if (reportedWaiting) AetherGlobals.LOGGER.info("[DungeonFix] Site rejected after loading at {}", position);
            DungeonMap.remove(this.id);
            return false;
        }

        Random rand = new Random(seed);
        generated = this.placeDungeon(world, rand);

        if (!generated) DungeonMap.remove(this.id);
        return generated;
    }

    protected void onDungeonRemoved(World world) {
        if (generated) {
            unlock(world);
            if (DungeonMap.DUNGEON_MAP.get(id) != null) {
                DungeonMap.DUNGEON_MAP.remove(id);
            }

            if (treasureDoor != null) {
                for (WorldFeaturePoint coordinate : treasureDoor) {
                    ParticleMaker.spawnParticle(world, "smoke", coordinate.getX(), coordinate.getY() + 0.8F, coordinate.getZ(), 0.0, 0.0, 0.0, 0);
                    ParticleMaker.spawnParticle(world, "largesmoke", coordinate.getX(), coordinate.getY() + 0.8F, coordinate.getZ(), 0.0, 0.0, 0.0, 0);
                    world.setBlockTypeDataNotify(new TilePos(coordinate.getX(), coordinate.getY(), coordinate.getZ()), Blocks.getBlock(doorReplacementID), doorReplacementMeta);
                }
            }

            if (clearArea != null) {
                iterate3d(clearArea, p -> {
                    TilePos tilePos = new TilePos(p.getX(), p.getY(), p.getZ());
                    Block<?> block = world.getBlockType(tilePos);
                    BlockLogic logic = block.getLogic();
                    if (logic instanceof BlockLogicLocked logicLocked) {
                        world.setBlockTypeNotify(tilePos, logicLocked.getReplacement());
                    } else if (logic instanceof BlockLogicTrapped logicTrapped) {
                        world.setBlockTypeNotify(tilePos, logicTrapped.getReplaceOnClear());
                    } else if (logic instanceof BlockLogicDungeonDoor) {
                        world.setBlockTypeNotify(tilePos, Blocks.AIR);
                    }
                });
            }
        }
    }

    public CompoundTag saveStructureData(@NonNull CompoundTag data) {
        data.putInt("doorReplacementID", this.doorReplacementID);
        data.putInt("doorReplacementMeta", this.doorReplacementMeta);
        data.putBoolean("entranceLocked", this.entranceLocked);

        if (this.clearArea != null) {
            data.put("clearPos1", this.clearArea.first().toCompoundTag());
            data.put("clearPos2", this.clearArea.second().toCompoundTag());
        }

        if (this.treasureDoor != null && !this.treasureDoor.isEmpty()) {
            ListTag blockList = new ListTag();

            for (WorldFeaturePoint b : this.treasureDoor) blockList.addTag(b.toCompoundTag());
            data.put("blocksDestroyOnDeath", blockList);
        }

        if (this.entranceDoor != null && !this.entranceDoor.isEmpty()) {
            ListTag blockList = new ListTag();
            for (WorldFeatureBlock b : this.entranceDoor) blockList.addTag(b.toCompoundTag());
            data.put("blocksDungeonEntrance", blockList);
        }

        return data;
    }

    public void loadStructureData(@NonNull CompoundTag data) {
        this.doorReplacementID = data.getInteger("doorReplacementID");
        this.doorReplacementMeta = data.getInteger("doorReplacementMeta");
        this.entranceLocked = data.getBoolean("entranceLocked");

        this.position = WorldFeaturePoint.fromCompoundTag(data.getCompound("position"));

        this.clearArea = new ObjectObjectMutablePair<>(
            WorldFeaturePoint.fromCompoundTag(data.getCompound("clearPos1")),
            WorldFeaturePoint.fromCompoundTag(data.getCompound("clearPos2"))
        );

        if (this.clearArea.first() == null || this.clearArea.second() == null) {
            this.clearArea = null;
        }

        ListTag treasureDoorNBT = data.getList("blocksDestroyOnDeath");

        List<WorldFeaturePoint> worldFeaturePoints = new ArrayList<>();

        for (int i = 0; i < treasureDoorNBT.tagCount(); i++) {
            CompoundTag blockNBT = (CompoundTag) treasureDoorNBT.tagAt(i);
            worldFeaturePoints.add(WorldFeaturePoint.fromCompoundTag(blockNBT));
        }

        this.treasureDoor = worldFeaturePoints;

        ListTag entranceDoorNBT = data.getList("blocksDungeonEntrance");
        List<WorldFeatureBlock> worldFeatureBlocks = new ArrayList<>();

        for (int i = 0; i < entranceDoorNBT.tagCount(); i++) {
            CompoundTag blockNBT = (CompoundTag) entranceDoorNBT.tagAt(i);
            worldFeatureBlocks.add(WorldFeatureBlock.fromCompoundTag(blockNBT));
        }

        this.entranceDoor = worldFeatureBlocks;

    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isGenerated() {
        return generated;
    }

    public void setGenerated(boolean generated) {
        this.generated = generated;
    }

    public void tick(World world) {

    }
}

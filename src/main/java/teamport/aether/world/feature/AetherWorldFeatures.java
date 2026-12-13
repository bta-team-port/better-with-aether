package teamport.aether.world.feature;

import net.fabricmc.loader.api.FabricLoader;
import teamport.aether.world.feature.chest.dungeon.AetherBronzeDungeonChest;
import teamport.aether.world.feature.chest.dungeon.AetherGoldDungeonChest;
import teamport.aether.world.feature.chest.dungeon.AetherSilverDungeonChest;
import teamport.aether.world.feature.chest.treasure.AetherBronzeTreasureChest;
import teamport.aether.world.feature.chest.treasure.AetherGoldTreasureChest;
import teamport.aether.world.feature.chest.treasure.AetherSilverTreasureChest;
import teamport.aether.world.feature.dungeon.bronze.WorldFeatureAetherBronzeDungeon;
import teamport.aether.world.feature.dungeon.bronze.component.*;
import teamport.aether.world.feature.dungeon.gold.WorldFeatureAetherGoldDungeon;
import teamport.aether.world.feature.dungeon.silver.WorldFeatureAetherSilverDungeon;
import teamport.aether.world.feature.terrain.*;
import teamport.aether.world.feature.terrain.WorldFeatureAetherStalagmite;
import teamport.aether.world.feature.util.RotationBlockTest;

import static net.minecraft.core.net.command.util.CommandHelper.registerWorldFeatureClass;

public class AetherWorldFeatures {
    private AetherWorldFeatures(){}

    private static boolean hasInit = false;

    public static void init() {
        if (!hasInit) {
            hasInit = true;
            initializeWorldFeatures();
        }

    }

    private static void initializeWorldFeatures() {
        registerWorldFeatureClass(WorldFeatureAetherBronzeDungeon.class, "Maze");
        registerWorldFeatureClass(WorldFeatureAetherSilverDungeon.class, "Temple");
        registerWorldFeatureClass(WorldFeatureAetherGoldDungeon.class, "Sanctuary");
        registerWorldFeatureClass(WorldFeatureAetherClouds.class, "Clouds");
        registerWorldFeatureClass(WorldFeatureAetherLiquid.class, "AetherLakes");
        registerWorldFeatureClass(WorldFeatureAetherOre.class, "AetherOre");
        registerWorldFeatureClass(WorldFeatureSkyrootTree.class, "TreeSkyroot");
        registerWorldFeatureClass(WorldFeatureAetherTreeGoldenOak.class, "TreeGoldenSkyroot");
        registerWorldFeatureClass(WorldFeatureAetherQuicksoil.class, "Quicksoil");

        registerWorldFeatureClass(AetherGoldTreasureChest.class, "SanctuaryTreasureChest");
        registerWorldFeatureClass(AetherSilverTreasureChest.class, "TempleTreasureChest");
        registerWorldFeatureClass(AetherBronzeTreasureChest.class, "MazeTreasureChest");

        registerWorldFeatureClass(AetherGoldDungeonChest.class, "SanctuaryDungeonChest");
        registerWorldFeatureClass(AetherSilverDungeonChest.class, "TempleDungeonChest");
        registerWorldFeatureClass(AetherBronzeDungeonChest.class, "MazeDungeonChest");

        registerWorldFeatureClass(WorldFeatureAetherStalagmite.class, "Stalagmite"); // experimental stalagmite, currently unused
//        registerWorldFeatureClass(WorldFeatureAetherLake.class, "AdjustedLake"); // experimental under hang lake

        /// for testing bronze dungeon rooms
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            registerWorldFeatureClass(BossRoom.class, "DebugMazeBoss");
            registerWorldFeatureClass(StorageRoom.class, "DebugMazeDisplay");
            registerWorldFeatureClass(HallwayRoom.class, "DebugMazeHallway");
            registerWorldFeatureClass(JumpRoom.class, "DebugMazeJump");
            registerWorldFeatureClass(SpikerRoom.class, "DebugMazeSpiker");
            registerWorldFeatureClass(StairwellRoom.class, "DebugMazeWell");
            registerWorldFeatureClass(TallRoom.class, "DebugMazeTall");
            registerWorldFeatureClass(TreasureChestRoom.class, "DebugMazeTreasureChest");
            registerWorldFeatureClass(TreasureOreRoom.class, "DebugMazeTreasureOre");
            registerWorldFeatureClass(StorageRoom.class, "DebugMazeStorage");
            registerWorldFeatureClass(DisplayRoom.class, "DebugDisplay");
            registerWorldFeatureClass(RotationBlockTest.class, "DebugRotationBlocks");

            // testing new features

        }
    }
}

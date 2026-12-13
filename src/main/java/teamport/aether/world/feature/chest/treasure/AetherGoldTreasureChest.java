package teamport.aether.world.feature.chest.treasure;

import net.minecraft.core.WeightedRandomBag;
import net.minecraft.core.WeightedRandomLootObject;
import teamport.aether.block.AetherBlocks;
import teamport.aether.item.AetherItems;
import teamport.aether.world.feature.chest.dungeon.AetherDungeonChest;
import teamport.aether.world.feature.chest.dungeon.AetherGoldDungeonChest;
import teamport.aether.world.feature.dungeon.gold.WorldFeatureAetherGoldDungeon;

public class AetherGoldTreasureChest extends AetherTreasureChest {
    private static final WeightedRandomBag<WeightedRandomLootObject> TREASURE = new WeightedRandomBag<>();

    static {
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_SWORD_PIG.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_SWORD_VAMPIRE.getDefaultStack(), 1), 175.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_SWORD_FLAME.getDefaultStack(), 1), 150.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_SWORD_PHOENIX.getDefaultStack(), 1), 100.0);

        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_GLOVES_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_BOOTS_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_HELMET_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_CHESTPLATE_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_LEGGINGS_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_WOLF_PHOENIX.getDefaultStack(), 1), 200.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ULT_GLOVES.getDefaultStack()), 100.0);

        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.LIFESHARD.getDefaultStack(), 1, 2), 100.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_DUNGEON_COMPASS.getDefaultStack()), 100.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.RECORD_NETHER.getDefaultStack()), 100.0);

        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_CAPE_INVISIBILITY.getDefaultStack()), 175.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.ARMOR_SHIELD_REPULSION.getDefaultStack()), 150.0);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_BOW_PHOENIX.getDefaultStack()), 200);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_AXE_PHOENIX.getDefaultStack(), 1), 200);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_PICKAXE_PHOENIX.getDefaultStack(), 1), 200);
        TREASURE.addEntry(new WeightedRandomLootObject(AetherItems.TOOL_SHOVEL_PHOENIX.getDefaultStack()), 200);
    }

    public AetherGoldTreasureChest() {
        super(AetherBlocks.CHEST_DUNGEON_GOLD_LOCKED, 4, AetherGoldDungeonChest::generateLoot, TREASURE);
        this.guaranteedRare = 6;
    }
}

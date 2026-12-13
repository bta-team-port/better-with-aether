package teamport.aether.world.feature.chest.dungeon;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.WorldFeatureInterface;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import teamport.aether.world.feature.util.WorldFeatureBlock;
import teamport.aether.world.feature.util.WorldFeatureComponent;

import java.util.List;
import java.util.Random;

public abstract class AetherDungeonChest implements WorldFeatureInterface {
    private final int chestMetadata;
    private final Block<?> chest;
    private final WorldFeatureComponent.LootGenerator lootGenerator;

    protected AetherDungeonChest(Block<?> chest, int chestMetadata, WorldFeatureComponent.LootGenerator lootGenerator) {
        this.chest = chest;
        this.chestMetadata = chestMetadata;
        this.lootGenerator = lootGenerator;
    }

    public boolean place(@NonNull World world, @NonNull Random random, @NonNull TilePosc pos) {
        this.replaceChest(world, pos);
        return AetherDungeonChest.populateChest(world, random, pos, this.lootGenerator);
    }

    public static boolean populateChest(@NotNull World world, @NotNull Random random, @NonNull WorldFeatureBlock wfb, WorldFeatureComponent.LootGenerator lootGenerator){
        return AetherDungeonChest.populateChest(world, random, new TilePos(wfb.getX(), wfb.getY(), wfb.getZ()), lootGenerator);
    }

    public static boolean populateChest(@NotNull World world, @NotNull Random random, @NotNull TilePosc pos, WorldFeatureComponent.LootGenerator lootGenerator) {
        Container inventory = getOrCreateChestInventory(world, pos);
        if (inventory == null) {
            return false;
        }
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            inventory.setItem(i, null);
        }
        List<ItemStack> normalLoot = lootGenerator.generate(random);
        for (ItemStack stack : normalLoot) {
            placeItemInChest(random, stack, inventory);
        }
        return true;
    }

    private void replaceChest(@NotNull World world, @NotNull TilePosc pos) {
        Block<?> block = world.getBlockType(pos);
        int placedChestMeta = world.getBlockData(pos);
        if (block != this.chest) {
            if(this.chestMetadata != placedChestMeta){
                world.setBlockTypeData(pos, this.chest, this.chestMetadata);
            }
            world.setBlockTypeNotify(pos, this.chest);
        }
        if(this.chestMetadata != placedChestMeta){
            world.setBlockTypeData(pos, this.chest, this.chestMetadata);
        }
    }

    public static @Nullable Container getOrCreateChestInventory(@NonNull World world, TilePosc pos) {
        TileEntity tileEntity = world.getTileEntity(pos);
        if (tileEntity == null) {
            Block<?> block = world.getBlockType(pos);
            if (block.entitySupplier == null) {
                return null;
            }
            tileEntity = block.entitySupplier.get();
            world.setTileEntity(pos, tileEntity);
        }
        if (!(tileEntity instanceof Container)) {
            return null;
        }
        return BlockLogicChest.getInventory(world, pos);
    }

    public static void placeItemInChest(Random random, @Nullable ItemStack itemstack, @NonNull Container inventory) {
        if (itemstack == null) return;
        int invSize = inventory.getContainerSize();
        int index = random.nextInt(invSize);
        int count = invSize;
        while (count-- > 0) {
            ItemStack stack = inventory.getItem(index);
            if (stack == null) {
                break;
            }
            if (stack.itemID == itemstack.itemID) {
                if (stack.getMaxStackSize() >= stack.stackSize + itemstack.stackSize) {
                    itemstack.stackSize += stack.stackSize;
                    break;
                } else {
                    itemstack.stackSize = itemstack.stackSize - stack.getMaxStackSize() + stack.stackSize;
                    stack.stackSize = stack.getMaxStackSize();
                }
            }
            index++;
            if (index >= invSize) {
                index = 0;
            }
        }
        inventory.setItem(index, itemstack);
    }

}

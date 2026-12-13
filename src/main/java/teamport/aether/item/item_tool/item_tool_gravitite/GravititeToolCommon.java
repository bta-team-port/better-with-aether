package teamport.aether.item.item_tool.item_tool_gravitite;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import teamport.aether.entity.MobUtil;
import teamport.aether.entity.floating_block.EntityFloatingBlock;
import turniplabs.halplibe.helper.EnvironmentHelper;

public interface GravititeToolCommon {
    default boolean floatBlock(@NonNull ItemStack itemstack, @NonNull World world, @Nullable Player player, @NonNull TilePosc blockPos) {
        Block<?> block = world.getBlockType(blockPos);
        Block<?> blockAbove = world.getBlockType(blockPos.up(new TilePos()));
        // because otherwise it not possible to open chests
        if (block.getHardness() < 0
            || blockAbove.id() != Blocks.COBWEB.id()
            && !blockAbove.hasTag(BlockTags.PLACE_OVERWRITES)
        ) {
            return false;
        }
        if (EnvironmentHelper.isMultiplayerClient()) {
            return true;
        }
        TileEntity tileEntity = world.getTileEntity(blockPos);
        int metadata = world.getBlockData(blockPos);
        world.removeTileEntity(blockPos);
        world.setBlockTypeNotify(blockPos, Blocks.AIR);
        EntityFloatingBlock entityFloatingBlock = new EntityFloatingBlock(world, (double) blockPos.x() + 0.5F, (double) blockPos.y() + 0.5F, (double) blockPos.z() + 0.5F, block.id(), metadata, tileEntity);
        entityFloatingBlock.setHasRemovedBlock(true);
        world.entityJoinedWorld(entityFloatingBlock);
        itemstack.damageItem(1, player);
        return true;
    }

    default boolean hitEntity(@NonNull ItemStack itemstack, @NonNull Mob target, @NonNull Mob attacker) {
        if (target instanceof Mob && target.hurtTime == 10) {
            if(attacker.isSneaking() && attacker instanceof Player){
                MobUtil.knockback(target, attacker, 3.0F/4.0F, 0.4f);
            }else{
                MobUtil.knockback(target, attacker, 0.4f, 3.0F/4.0F);
            }
        }
        return true;
    }
}

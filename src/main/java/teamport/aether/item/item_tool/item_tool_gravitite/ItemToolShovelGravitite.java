package teamport.aether.item.item_tool.item_tool_gravitite;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityActivator;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import teamport.aether.block.AetherBlockTags;
import teamport.aether.entity.MobUtil;
import teamport.aether.entity.floating_block.EntityFloatingBlock;
import teamport.aether.item.AetherHasCustomDamageType;
import teamport.aether.item.item_tool.ItemToolShovelAether;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.Random;

public class ItemToolShovelGravitite extends ItemToolShovelAether implements AetherHasCustomDamageType {
    private static final float KNOCKBACK_STRENGTH = 3.0F / 4.0F;
    private static final float LIFT = KNOCKBACK_STRENGTH;

    public ItemToolShovelGravitite(String name, String namespaceId, int id, ToolMaterial enumtoolmaterial) {
        super(name, namespaceId, id, enumtoolmaterial);
    }

    @Override
    public boolean hitEntity(@NonNull ItemStack itemstack, @NonNull Mob target, @NonNull Mob attacker) {
        if (target instanceof Mob && target.hurtTime == 10) {
            if (attacker.isSneaking() && attacker instanceof Player) {
                MobUtil.knockback(target, attacker, KNOCKBACK_STRENGTH, 0.4f);
            } else {
                MobUtil.knockback(target, attacker, 0.4f, LIFT);
            }
        }
        return super.hitEntity(itemstack, target, attacker);
    }

    @Override
    public boolean onUseOnBlock(@NonNull ItemStack selfStack, @NonNull World world, @Nullable Player player, @NonNull TilePosc blockPos, @NonNull Side side, double xHit, double yHit) {
        if (player != null && player.isSneaking()) {
            Block<?> block = world.getBlockType(blockPos);
            if (!block.hasTag(AetherBlockTags.MINEABLE_BY_AETHER_SHOVEL)) {
                return block.onInteracted(world, blockPos, player, side, xHit, yHit);
            }

            return this.floatBlock(selfStack, world, player, blockPos);
        }

        return super.onUseOnBlock(selfStack, world, player, blockPos, side, xHit, yHit);
    }


    public boolean floatBlock(@NonNull ItemStack itemstack, @NonNull World world, Player player, @NonNull TilePosc blockPos) {
        Block<?> block = world.getBlockType(blockPos);
        Block<?> blockAbove = world.getBlockType(blockPos.up(new TilePos()));
        // because otherwise it not possible to open chests
        if (!block.hasTag(AetherBlockTags.MINEABLE_BY_AETHER_SHOVEL) || !player.isSneaking() || block.getHardness() < 0 || blockAbove.id() != Blocks.COBWEB.id() && !blockAbove.hasTag(BlockTags.PLACE_OVERWRITES)) {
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

    @Override
    public void onUseByActivator(
        @NotNull ItemStack selfStack,
        @NotNull World world,
        @NotNull TileEntityActivator activator,
        @NotNull Random random,
        @NotNull TilePosc blockPos,
        @NotNull Direction direction,
        double offX, double offY, double offZ
    ) {
        this.onUseOnBlock(selfStack, world, null, blockPos.add(direction, new TilePos()), direction.side(), blockPos.x(), blockPos.z());
    }

    @Override
    public DamageType getDamageType() {
        return DamageType.FALL;
    }
}

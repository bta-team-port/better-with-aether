package teamport.aether.item.item_tool.item_tool_gravitite;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntityActivator;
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
import teamport.aether.item.AetherHasCustomDamageType;
import teamport.aether.item.item_tool.ItemToolPickaxeAether;

import java.util.Random;

public class ItemToolPickaxeGravitite extends ItemToolPickaxeAether implements AetherHasCustomDamageType, GravititeToolCommon {

    public ItemToolPickaxeGravitite(String name, String namespaceId, int id, ToolMaterial enumtoolmaterial) {
        super(name, namespaceId, id, enumtoolmaterial);
    }

    @Override
    public boolean hitEntity(@NonNull ItemStack itemstack, @NonNull Mob target, @NonNull Mob attacker) {
        GravititeToolCommon.super.hitEntity(itemstack, target, attacker);
        return super.hitEntity(itemstack, target, attacker);
    }

    @Override
    public boolean onUseOnBlock(@NonNull ItemStack selfStack, @NonNull World world, @Nullable Player player, @NonNull TilePosc blockPos, @NonNull Side side, double xHit, double yHit) {
        if (player != null ) {
            Block<?> block = world.getBlockType(blockPos);
            if (block.hasTag(AetherBlockTags.MINEABLE_BY_AETHER_PICKAXE) && player.isSneaking()) {
                return this.floatBlock(selfStack, world, player, blockPos);
            }
            return block.onInteracted(world, blockPos, player, side, xHit, yHit);
        }
        return super.onUseOnBlock(selfStack, world, player, blockPos, side, xHit, yHit);
    }

    @Override
    public void onUseByActivator(
        @NotNull ItemStack selfStack,
        @NotNull World world,
        @NotNull TileEntityActivator activator,
        @NotNull Random random,
        @NotNull TilePosc activatorPos,
        @NotNull Direction direction,
        double offX, double offY, double offZ
    ) {
        TilePos blockPos = activatorPos.add(direction, new TilePos());
        Block<?> block = world.getBlockType(blockPos);
        if (!block.hasTag(AetherBlockTags.MINEABLE_BY_AETHER_PICKAXE)) {
            return;
        }
        this.floatBlock(selfStack, world, null, blockPos);
    }

    @Override
    public DamageType getDamageType(){
        return DamageType.FALL;
    }
}

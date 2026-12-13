package teamport.aether.item.item_tool.item_tool_gravitite;

import net.minecraft.core.block.entity.TileEntityActivator;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import teamport.aether.entity.MobUtil;
import teamport.aether.item.AetherHasCustomDamageType;
import teamport.aether.item.item_tool.ItemToolSwordAether;

import java.util.Random;

public class ItemToolSwordGravitite extends ItemToolSwordAether implements AetherHasCustomDamageType {
    private static final float KNOCKBACK_STRENGTH = 1.0F;
    private static final float LIFT = KNOCKBACK_STRENGTH;

    public ItemToolSwordGravitite(String name, String namespaceId, int id, ToolMaterial enumtoolmaterial) {
        super(name, namespaceId, id, enumtoolmaterial);
    }

    @Override
    public boolean hitEntity(@NonNull ItemStack itemstack, @NonNull Mob target, @NonNull Mob attacker) {
        if (target instanceof Mob && target.hurtTime == 10) {
            if(attacker.isSneaking() && attacker instanceof Player){
                MobUtil.knockback(target, attacker,KNOCKBACK_STRENGTH, 0.4f);
            }else{
                MobUtil.knockback(target, attacker, 0.4f, LIFT);
            }
        }
        return super.hitEntity(itemstack, target, attacker);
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
    public DamageType getDamageType(){
        return DamageType.FALL;
    }
}

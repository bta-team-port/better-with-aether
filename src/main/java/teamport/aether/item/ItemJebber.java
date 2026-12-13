package teamport.aether.item;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityActivator;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.LevelListener;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import teamport.aether.block.AetherBlockTags;
import teamport.aether.entity.DamageInstance;
import teamport.aether.entity.projectile.ProjectileRainBow;
import teamport.aether.mixin.accessors.EntityAccessor;

import java.util.List;
import java.util.Random;

import static teamport.aether.entity.DamageInstance.inst;

public class ItemJebber extends Item {

	public ItemJebber(String translationKey, String namespaceId, int id, ToolMaterial material) {
		super(translationKey, namespaceId, id);
		this.maxStackSize = 1;
		this.setMaxDamage(material.getDurability());
	}

    @Override
    public @Nullable ItemStack onUse(@NotNull ItemStack selfStack, @NotNull World world, @NotNull Player player) {
        if (player.attackTime <= 0) {
            player.attackTime = 20;
            player.swingItem();
            //TODO find a better sound
            player.world.playSoundAtEntity(player, player, "aether_battle:wand.laser.shot",
                0.4F + ((EntityAccessor)player).getRandom().nextFloat() * 0.2f,
                0.9F + ((EntityAccessor)player).getRandom().nextFloat() * 0.9f
            );
            return this.shootBeam(selfStack, world, player);
        }
        return selfStack;
    }

	private ItemStack shootBeam(ItemStack itemstack, World world, Player player) {
		Random random = world.rand;
		DamageInstance[] instances = this.setUpDamage(random);
		DamageInstance instance = instances[0];
        ProjectileRainBow rainBow = new ProjectileRainBow(world, player, instance);
        rainBow.setName(itemstack.getCustomName(), itemstack.getCustomColor());
        if (instances.length == 1) {
            world.entityJoinedWorld(rainBow);
			itemstack.damageItem(instance.getDamage(), player);
			return itemstack;
		}
        world.entityJoinedWorld(rainBow);
		itemstack.damageItem(1, player);
		return itemstack;
	}

	public DamageInstance[] setUpDamage(Random random) {
        List<DamageType> damageTypeList = DamageType.values();
		int damageInstancesCount = random.nextInt(2);
        int totalDamage = random.nextInt(7) + 5;
        if(damageInstancesCount == 1){
            return new DamageInstance[]{new DamageInstance(damageTypeList.get(random.nextInt(damageTypeList.size())), totalDamage)};
        }
        DamageInstance[] damageInstances = new DamageInstance[damageInstancesCount + 1];
        for(int i = damageInstancesCount; i >= 0; i--){
            DamageType type = damageTypeList.get(random.nextInt(damageTypeList.size()));
            int damage = random.nextInt(totalDamage - i);
            damageInstances[i] = new DamageInstance(type, damage);
            totalDamage -= damage;
        }
        return damageInstances;
	}

    @Override
    public boolean canHarvestBlock(@NotNull ItemStack selfStack, @NotNull Mob mob, @NotNull Block<?> block) {
        return false;
    }
}

package teamport.aether.models;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.type.tag.WorldTypeTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemModelSkyrootBucketWater extends ItemModelStandard {
    public static final IconCoordinate WATERBOILING = TextureRegistry.getTexture("aether:item/waterboiling");

    public ItemModelSkyrootBucketWater(@NotNull Item item) {
        super(item);
    }

    @Override
    public @NotNull IconCoordinate getIcon(@Nullable Entity entity, @NotNull ItemStack itemStack) {
        World context = entity != null ? entity.world : Minecraft.getMinecraft().currentWorld;
        return context != null && context.getWorldType().hasTag(WorldTypeTags.NETHER) ? WATERBOILING : super.getIcon(entity, itemStack);
    }
}

package spout.gamecontent.datadriven.block.mixin;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import spout.gamecontent.datadriven.block.DyeColorDecorator;

/**
 * Mixin applying {@link DyeColorDecorator} to {@link StainedGlassPaneBlock}..
 */
@Mixin(StainedGlassPaneBlock.class)
public abstract class DyeColorDecoratorStainedGlassPaneBlockMixin implements DyeColorDecorator {

    @Shadow
    @Final
    private DyeColor color;

    @Override
    public DyeColor spout$getDyeColor() {
        return this.color;
    }

}

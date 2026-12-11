package spout.gamecontent.datadriven.block.mixin;

import net.minecraft.world.level.block.AbstractCrystalClusterBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.gamecontent.datadriven.block.AbstractCrystalClusterBlockSizeDecorator;

/**
 * Mixin applying {@link AbstractCrystalClusterBlockSizeDecorator}.
 */
@Mixin(AbstractCrystalClusterBlock.class)
public abstract class BlockSizeDecoratorAbstractCrystalClusterBlockMixin implements AbstractCrystalClusterBlockSizeDecorator {

    @Unique
    private float spout$width;

    @Unique
    private float spout$height;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(
        float height,
        float width,
        BlockBehaviour.Properties properties,
        CallbackInfo ci
    ) {
        this.spout$height = height;
        this.spout$width = width;
    }

    @Unique
    @Override
    public float spout$getWidth() {
        return this.spout$width;
    }

    @Unique
    @Override
    public float spout$getHeight() {
        return this.spout$height;
    }

}

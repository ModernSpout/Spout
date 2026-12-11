package spout.gamecontent.datadriven.block.subtypes.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import spout.gamecontent.datadriven.block.subtypes.BlockBehaviourMaxVerticalOffsetDecorator;

/**
 * Mixin applying {@link BlockBehaviourMaxVerticalOffsetDecorator}.
 */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMaxVerticalOffsetDecoratorBlockBehaviourMixin implements BlockBehaviourMaxVerticalOffsetDecorator {

    @Invoker("getMaxVerticalOffset")
    public abstract float invokeGetMaxVerticalOffset();

    @Override
    public float spout$getMaxVerticalOffset() {
        return this.invokeGetMaxVerticalOffset();
    }

}

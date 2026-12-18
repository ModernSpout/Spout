package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.clientview.clientmod.protocol.ClientFire;
import spout.clientview.clientmod.protocol.ClientModStateHandler;
import spout.clientview.clientmod.protocol.FireAppearance;

@Mixin(BaseFireBlock.class)
public abstract class FireContactMixin {
    @Inject(method = "entityInside", at = @At("HEAD"))
    private void rememberLocalContact(BlockState state, Level level, BlockPos pos, Entity entity,
                                      InsideBlockEffectApplier effects, boolean precise, CallbackInfo ci) {
        if (entity instanceof ClientFire.LocalContact contact && ClientModStateHandler.supportsEntityFire()) {
            contact.spout$touchFire(FireAppearance.of((BaseFireBlock) state.getBlock()));
        }
    }
}

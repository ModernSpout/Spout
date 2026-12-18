package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.clientview.clientmod.protocol.ClientFire;

@Mixin(EntityRenderer.class)
public abstract class FireRenderStateMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void copyFireAppearance(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        ((ClientFire) state).spout$setFire(ClientFire.appearance(entity));
    }
}

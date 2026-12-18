package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import spout.clientview.clientmod.protocol.ClientFire;
import spout.clientview.clientmod.protocol.FireAppearance;

@Mixin({Entity.class, EntityRenderState.class})
public abstract class ClientFireMixin implements ClientFire {
    @Unique private @Nullable FireAppearance spout$fire;

    @Override
    public @Nullable FireAppearance spout$getFire() {
        return this.spout$fire;
    }

    @Override
    public void spout$setFire(@Nullable FireAppearance appearance) {
        this.spout$fire = appearance;
    }
}

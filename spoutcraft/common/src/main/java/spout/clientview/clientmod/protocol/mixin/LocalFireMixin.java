package spout.clientview.clientmod.protocol.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import spout.clientview.clientmod.protocol.ClientFire;
import spout.clientview.clientmod.protocol.FireAppearance;

@Mixin(LocalPlayer.class)
public abstract class LocalFireMixin extends AbstractClientPlayer implements ClientFire.LocalContact {
    @Unique private int spout$contactTick;
    @Unique private @Nullable FireAppearance spout$contactFire;

    protected LocalFireMixin(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public void spout$touchFire(@Nullable FireAppearance appearance) {
        this.spout$contactTick = this.tickCount;
        this.spout$contactFire = appearance;
    }

    @Override
    public @Nullable FireAppearance spout$predictedFire() {
        // The local player can render contact flames before the server's ignition threshold.
        // Never carry this prediction beyond contact or override a confirmed burn.
        if (this.spout$contactTick != this.tickCount || this.getSharedFlag(FLAG_ONFIRE)) return null;
        return this.spout$contactFire;
    }
}

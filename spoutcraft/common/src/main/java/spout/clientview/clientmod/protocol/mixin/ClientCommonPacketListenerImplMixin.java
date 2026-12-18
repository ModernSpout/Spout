package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.clientview.clientmod.protocol.ClientModCustomContentPacketPayload;
import spout.clientview.clientmod.protocol.ClientModStateHandler;
import spout.clientview.clientmod.protocol.ClientFire;
import spout.clientview.clientmod.protocol.FireAppearancePayload;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void handleSpoutCustomPayload(ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
        CustomPacketPayload payload = packet.payload();
        if (payload instanceof FireAppearancePayload fire) {
            Minecraft client = Minecraft.getInstance();
            // Use the same queue as entity metadata so a clear cannot overtake the burning flag.
            var listener = (ClientCommonPacketListenerImpl) (Object) this;
            PacketUtils.ensureRunningOnSameThread(packet, listener, client.packetProcessor());
            if (client.getConnection() == listener && client.level != null && ClientModStateHandler.supportsEntityFire()) {
                var entity = client.level.getEntity(fire.entityId());
                if (entity != null) ((ClientFire) entity).spout$setFire(fire.appearance());
            }
            ci.cancel();
            return;
        }
        if (payload instanceof ClientModCustomContentPacketPayload spoutPayload) {
            Minecraft client = Minecraft.getInstance();
            if (client.isSameThread()) {
                ClientModStateHandler.onReceiveClientModCustomContentPacket(spoutPayload);
            } else {
                client.execute(() -> ClientModStateHandler.onReceiveClientModCustomContentPacket(spoutPayload));
            }
            ci.cancel();
        }
    }

}

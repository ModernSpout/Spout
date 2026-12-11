package spout.clientui.command.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.clientui.command.SpoutcraftCommand;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    // @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    // private void runSpoutcraftCommand(String command, CallbackInfo ci) {
    //     if (SpoutcraftCommand.executeIfSpoutcraftCommand(command)) {
    //         ci.cancel();
    //     }
    // }

}

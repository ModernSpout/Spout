package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import spout.clientview.clientmod.protocol.ClientFire;

@Mixin(ScreenEffectRenderer.class)
public abstract class FireOverlayMixin {
    @ModifyArg(method = "submit", index = 2, at = @At(value = "INVOKE", target =
        "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitFire(" +
        "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;" +
        "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
    private TextureAtlasSprite selectOverlay(TextureAtlasSprite vanilla) {
        var player = Minecraft.getInstance().player;
        var fire = player == null ? null : ClientFire.appearance(player);
        return fire == null ? vanilla : ClientFire.sprite(vanilla, fire.flame1());
    }
}

package spout.clientview.clientmod.protocol.mixin;

import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import spout.clientview.clientmod.protocol.ClientFire;

@Mixin(FlameFeatureRenderer.class)
public abstract class FlameFeatureRendererMixin {
    // Vanilla resolves one sprite pair per group. Substitute it per entity at submission.
    @ModifyArgs(method = "buildGroup", at = @At(value = "INVOKE", target =
        "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;prepare(" +
        "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer$Submit;" +
        "Lcom/mojang/blaze3d/vertex/VertexConsumer;" +
        "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;" +
        "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
    private void selectFlames(Args args) {
        FlameFeatureRenderer.Submit submit = args.get(0);
        var fire = ((ClientFire) submit.entityRenderState()).spout$getFire();
        if (fire != null) {
            args.set(2, ClientFire.sprite(args.get(2), fire.flame0()));
            args.set(3, ClientFire.sprite(args.get(3), fire.flame1()));
        }
    }
}

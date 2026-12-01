package spout.gamecontent.datadriven.block.subtypes.mixin;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BlockSetType.class)
public abstract class FallbackForNonVanillaBlockSetTypesMixin {

    @Shadow
    @Final
    private static Map<String, BlockSetType> TYPES;

    @ModifyArg(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/Codec;stringResolver(Ljava/util/function/Function;Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"
        ),
        index = 1
    )
    private static Function<String, BlockSetType> modifyDecoder(
        Function<String, BlockSetType> original
    ) {
        return name -> TYPES.getOrDefault(name, TYPES.get("stone"));
    }
}

package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ConstantBlockTint(
    int colorInHand,
    int colorInWorld
) implements BlockTint {

    public static final MapCodec<ConstantBlockTint> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.INT.fieldOf("color_in_hand").forGetter(ConstantBlockTint::colorInHand),
        Codec.INT.fieldOf("color_in_world").forGetter(ConstantBlockTint::colorInWorld)
    ).apply(instance, ConstantBlockTint::new));

    public ConstantBlockTint(int color) {
        this(color, color);
    }

    @Override
    public BlockTintType<?> getType() {
        return BlockTintTypes.CONSTANT;
    }

    @Override
    public Object toSource() {
        return BlockTintSourcesService.Provider.get().constant(this.colorInHand, this.colorInWorld);
    }

}

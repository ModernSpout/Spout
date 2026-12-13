package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.MapCodec;

/**
 * A {@link BlockTintType} defined by its {@link #codec()}.
 */
public record CodecBlockTintType<T extends BlockTint>(MapCodec<T> codec) implements BlockTintType<T> {
}

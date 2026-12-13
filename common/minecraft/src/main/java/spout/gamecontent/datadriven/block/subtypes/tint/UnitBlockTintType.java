package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;

/**
 * A {@link BlockTintType} with only one {@link BlockTint} type,
 * defined by its {@link BlockTint#toSource} implementation.
 */
public class UnitBlockTintType implements BlockTintType<BlockTint> {

    public final BlockTint tint;
    private final MapCodec<BlockTint> codec;

    public UnitBlockTintType(Supplier<Object> source) {
        this.tint = new BlockTint() {

            @Override
            public BlockTintType<?> getType() {
                return UnitBlockTintType.this;
            }

            @Override
            public Object toSource() {
                return source.get();
            }

        };
        this.codec = MapCodec.unit(this.tint);
    }

    @Override
    public MapCodec<BlockTint> codec() {
        return this.codec;
    }

}

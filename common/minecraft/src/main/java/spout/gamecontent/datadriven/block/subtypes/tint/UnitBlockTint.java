package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;

public record UnitBlockTint(
    Supplier<BlockTintType<?>> type,
    Supplier<Object> source
) implements BlockTint {

    public MapCodec<UnitBlockTint> getCodec() {
        return MapCodec.unit(this);
    }

    @Override
    public BlockTintType<?> getType() {
        return this.type.get();
    }

    @Override
    public Object toSource() {
        return this.source.get();
    }

}

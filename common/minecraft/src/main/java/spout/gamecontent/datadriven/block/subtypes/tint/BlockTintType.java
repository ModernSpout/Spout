package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.MapCodec;

public interface BlockTintType<T extends BlockTint> {

    MapCodec<T> codec();

}

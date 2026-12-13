package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.Codec;
import java.util.List;

public interface BlockTint {

    Codec<BlockTint> CODEC = BuiltInBlockTintTypeRegistry.BLOCK_TINT_TYPE.byNameCodec().dispatch(BlockTint::getType, BlockTintType::codec);

    Codec<List<BlockTint>> LIST_CODEC = CODEC.listOf(1, 1024);

    BlockTintType<?> getType();

    Object toSource();

}

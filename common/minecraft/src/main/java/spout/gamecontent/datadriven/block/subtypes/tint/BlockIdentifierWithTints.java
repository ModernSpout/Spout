package spout.gamecontent.datadriven.block.subtypes.tint;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import spout.clientview.clientmod.protocol.ClientModCustomContentPacketPayload;
import java.util.List;

/**
 * A pair of a block identifier with its tints,
 * for serialization as part of the custom content sent to the client mod.
 */
public record BlockIdentifierWithTints(
    Identifier identifier,
    List<BlockTint> tints
) implements ClientModCustomContentPacketPayload.Element.Contents {

    public static final MapCodec<BlockIdentifierWithTints> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Identifier.CODEC.fieldOf("identifier").forGetter(BlockIdentifierWithTints::identifier),
        BlockTint.LIST_CODEC.fieldOf("tints").forGetter(BlockIdentifierWithTints::tints)
    ).apply(instance, BlockIdentifierWithTints::new));

    public static final StreamCodec<FriendlyByteBuf, BlockIdentifierWithTints> STREAM_CODEC = StreamCodec.of(
        (buf, value) -> {
            buf.writeIdentifier(value.identifier);
            buf.writeJsonWithCodec(BlockTint.LIST_CODEC, value.tints);
        },
        buf ->
            new BlockIdentifierWithTints(buf.readIdentifier(), buf.readLenientJsonWithCodec(BlockTint.LIST_CODEC))
    );

    @Override
    public Type getType() {
        return Type.BLOCK_TINTS;
    }

}

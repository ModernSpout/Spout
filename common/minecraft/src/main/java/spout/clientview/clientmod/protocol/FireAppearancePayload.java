package spout.clientview.clientmod.protocol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import spout.branding.SpoutNamespace;

public record FireAppearancePayload(int entityId, @Nullable FireAppearance appearance) implements CustomPacketPayload {
    public static final int PROTOCOL = 11;
    public static final Type<FireAppearancePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SpoutNamespace.SPOUT, "entity_fire_v1"));
    public static final StreamCodec<FriendlyByteBuf, FireAppearancePayload> STREAM_CODEC =
        CustomPacketPayload.codec(FireAppearancePayload::write, FireAppearancePayload::new);

    private FireAppearancePayload(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readBoolean() ? new FireAppearance(buffer.readIdentifier(), buffer.readIdentifier()) : null);
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.appearance != null);
        if (this.appearance != null) {
            buffer.writeIdentifier(this.appearance.flame0());
            buffer.writeIdentifier(this.appearance.flame1());
        }
    }

    @Override
    public Type<FireAppearancePayload> type() {
        return TYPE;
    }
}

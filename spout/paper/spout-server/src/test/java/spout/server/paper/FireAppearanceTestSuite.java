package spout.server.paper;

import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;
import spout.clientview.clientmod.protocol.FireAppearance;
import spout.clientview.clientmod.protocol.FireAppearancePayload;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FireAppearanceTestSuite {
    private static final FireAppearance BROWN = new FireAppearance(
        Identifier.parse("colored_fire:block/brown_fire_0"), Identifier.parse("colored_fire:block/brown_fire_1"));

    @Test
    void gameplayCodecRoundTripsAppearanceAndClear() {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            var codec = ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC;
            var set = new ClientboundCustomPayloadPacket(new FireAppearancePayload(735, BROWN));
            var clear = new ClientboundCustomPayloadPacket(new FireAppearancePayload(735, null));
            codec.encode(buffer, set);
            codec.encode(buffer, clear);
            assertEquals(set, codec.decode(buffer));
            assertEquals(clear, codec.decode(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @org.junit.jupiter.api.BeforeAll
    static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    @Test
    void onlyVanillaSoulFireUsesSoulSpritesByDefault() {
        var soul = FireAppearance.of((BaseFireBlock) Blocks.SOUL_FIRE);
        assertEquals(new FireAppearance(Identifier.parse("minecraft:block/soul_fire_0"),
            Identifier.parse("minecraft:block/soul_fire_1")), soul);
        assertNull(FireAppearance.of((BaseFireBlock) Blocks.FIRE));
        assertNull(FireAppearance.of(mock(net.minecraft.world.level.block.SoulFireBlock.class)));
    }

    @Test
    void clearFollowsVanillaBurningFlag() {
        Entity entity = mock(Entity.class, CALLS_REAL_METHODS);
        entity.visualFire = net.kyori.adventure.util.TriState.NOT_SET;
        ServerLevel level = mock(ServerLevel.class);
        ServerChunkCache chunks = mock(ServerChunkCache.class);
        doReturn(level).when(entity).level();
        doReturn(735).when(entity).getId();
        when(level.getChunkSource()).thenReturn(chunks);
        doReturn(true).when(entity).getSharedFlag(0);
        entity.setRemainingFireTicks(1);
        entity.spoutSetFireAppearance(BROWN);
        clearInvocations(chunks);
        entity.clearFire();
        assertNull(entity.spoutFireAppearance());
        entity.spoutFlushFireClear();
        verifyNoInteractions(chunks);
        doReturn(false).when(entity).getSharedFlag(0);
        entity.spoutFlushFireClear();
        entity.spoutFlushFireClear();
        verify(chunks).sendToTrackingPlayersFiltered(eq(entity), any(), any());
    }

    @Test
    void replacingAndClearingAppearancePreservesBurnDuration() {
        Entity entity = mock(Entity.class, CALLS_REAL_METHODS);
        entity.setRemainingFireTicks(80);
        entity.spoutSetFireAppearance(BROWN);
        assertEquals(BROWN, entity.spoutFireAppearance());
        entity.spoutSetFireAppearance(null);
        assertNull(entity.spoutFireAppearance());
        assertEquals(80, entity.getRemainingFireTicks());
        entity.spoutSetFireAppearance(BROWN);
        entity.setRemainingFireTicks(1);
        assertEquals(BROWN, entity.spoutFireAppearance());
        entity.clearFire();
        assertNull(entity.spoutFireAppearance());
        assertEquals(0, entity.getRemainingFireTicks());
    }
}

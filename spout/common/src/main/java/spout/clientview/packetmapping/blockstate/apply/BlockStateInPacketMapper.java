package spout.clientview.packetmapping.blockstate.apply;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import spout.clientview.model.ClientView;
import spout.clientview.model.ClientViewImpl;
import spout.clientview.model.awarenesslevel.AwarenessLevels;
import spout.clientview.packetmapping.FallbackContextValueInPacketMapper;
import spout.clientview.packetmapping.clientviewlookup.ThreadLocalClientViewLookup;
import spout.configuration.SpoutGlobalConfiguration;
import spout.util.mapping.handle.MappingStep;
import spout.util.mapping.pipeline.PipelineMapper;
import spout.util.minecraft.blockstate.BlockStateStringConversion;
import java.util.stream.StreamSupport;

/**
 * Provides the functions to map block states in packets.
 */
public final class BlockStateInPacketMapper implements FallbackContextValueInPacketMapper<BlockState, BlockState, BlockStateMappingsApplicationContext> {

    private static BlockStateInPacketMapper instance;

    public static BlockStateInPacketMapper get() {
        if (instance == null) {
            instance = new BlockStateInPacketMapper();
        }
        return instance;
    }

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public BlockStateMappingsApplicationContext getFallbackContext() {
        return new BlockStateMappingsApplicationContext(ThreadLocalClientViewLookup.getThreadLocalClientViewOrFallback());
    }

    @Override
    public @Nullable BlockStateMappingsApplicationContext getDefaultActiveContext() {
        @Nullable ClientView clientView = ThreadLocalClientViewLookup.getThreadLocalClientView();
        if (clientView == null) {
            return null;
        }
        return new BlockStateMappingsApplicationContext(clientView);
    }

    @Override
    public BlockState applyWithNonNullContext(BlockState value, BlockStateMappingsApplicationContext context) {
        int awarenessLevelId = context.getClientView().getAwarenessLevel().getId();
        int valueIndexInRegistry = value.indexInBlockStateRegistry;
        // If there is a direct mapping, apply it
        @Nullable BlockState directMapping = OptimizedBlockStateMappings.getDirect(awarenessLevelId, valueIndexInRegistry);
        if (directMapping != null) {
            return directMapping;
        }
        // If there is a mapping chain, apply it
        MappingStep<BlockStateMappingHandle> @Nullable [] chain = OptimizedBlockStateMappings.getChain(awarenessLevelId, valueIndexInRegistry);
        if (chain != null) {
            return PipelineMapper.apply(new BlockStateMappingHandle(value, context, false), chain);
        }
        // No mappings need to be applied
        return value;
    }

    public boolean hasAnyMapping(int awarenessLevelId, int stateIndexInRegistry) {
        return OptimizedBlockStateMappings.getDirectIndex(awarenessLevelId, stateIndexInRegistry) != -1 || OptimizedBlockStateMappings.getChain(awarenessLevelId, stateIndexInRegistry) != null;
    }

    public boolean hasAnyMapping(int awarenessLevelId, BlockState state) {
        return this.hasAnyMapping(awarenessLevelId, state.indexInBlockStateRegistry);
    }

    /**
     * Analogous to {@link #applyWithDefaultActiveContext} but for {@link Block}s.
     */
    public Block applyToBlockWithDefaultActiveContext(Block value) {
        @Nullable BlockStateMappingsApplicationContext activeContext = this.getDefaultActiveContext();
        if (activeContext == null) {
            return value;
        }
        return apply(value.defaultBlockState(), activeContext).getBlock();
    }

    /**
     * Analogous to {@link #wrapBlockCodecWithDefaultActiveContextMapping} but for {@link Block}s.
     */
    public Codec<Block> wrapBlockCodecWithDefaultActiveContextMapping(Codec<Block> codec) {
        return new Codec<>() {

            @Override
            public <T> DataResult<T> encode(final Block i, final DynamicOps<T> dynamicOps, final T t) {
                return codec.encode(BlockStateInPacketMapper.this.applyToBlockWithDefaultActiveContext(i), dynamicOps, t);
            }

            @Override
            public <T> DataResult<Pair<Block, T>> decode(final DynamicOps<T> dynamicOps, final T t) {
                return codec.decode(dynamicOps, t);
            }

        };
    }

    /**
     * Check whether all custom block states have a mapping for common vanilla client views.
     */
    public static void checkMappingsExistForAllNonVanilla() {
        var verifyConfiguration = SpoutGlobalConfiguration.get().packetMapping.blockStates.verifyAllNonVanillaHaveMapping;
        if (!(verifyConfiguration.warnIfMissing || verifyConfiguration.stopServerIfMissing)) {
            return;
        }
        var nonVanillaBlockStates = StreamSupport.stream(Block.BLOCK_STATE_REGISTRY.spliterator(), false)
            .filter(state -> !state.isVanilla())
            .toList();
        var mapper = get();
        for (var awarenessLevel : AwarenessLevels.getThatDoNotAlwaysUnderstandsAllServerSideBlocks()) {
            var clientView = ClientViewImpl.getSimulatedForAwarenessLevel(awarenessLevel);
            var context = new BlockStateMappingsApplicationContext(clientView);
            for (var state : nonVanillaBlockStates) {
                var mapped = mapper.applyWithNonNullContext(state, context);
                if (!mapped.isVanilla()) {
                    LOGGER.warn("For client views of type {}, block state {}{}, which will cause vanilla clients to crash", awarenessLevel, BlockStateStringConversion.blockStateToString(state), state.equals(mapped) ? " has no mapping" : (" maps to " + BlockStateStringConversion.blockStateToString(mapped) + " (which is not vanilla)"));
                    LOGGER.warn("Please make sure to add block state mappings for {}", state.getBlock().keyInBlockRegistry);
                    LOGGER.warn("(This warning can be disabled in spout-global.yml)");
                    if (verifyConfiguration.stopServerIfMissing) {
                        LOGGER.warn("Stopping server because of an invalid block state mapping...");
                        throw new IllegalStateException("Stopping server because of an invalid block state mapping for " + BlockStateStringConversion.blockStateToString(state) + " for client views of type " + awarenessLevel);
                    }
                }
            }
        }
    }

}

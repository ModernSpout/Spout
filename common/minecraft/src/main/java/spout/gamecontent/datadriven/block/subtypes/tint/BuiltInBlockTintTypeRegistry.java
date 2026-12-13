package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import spout.gamecontent.datadriven.common.registry.bootstrap.SpoutBuiltInDataDrivenRegistryBootstrap;

/**
 * Holder for {@link #BLOCK_TINT_TYPE}.
 *
 * <p>
 * Analogous to {@link BuiltInRegistries}.
 * </p>
 */
public final class BuiltInBlockTintTypeRegistry {

    private BuiltInBlockTintTypeRegistry() {
        throw new UnsupportedOperationException();
    }

    public static final class BootstrapProvider implements SpoutBuiltInDataDrivenRegistryBootstrap.Provider {

        @Override
        public Registry<?> provideDataDrivenRegistry() {
            return BLOCK_TINT_TYPE;
        }

    }

    /**
     * A registry for block tint types.
     */
    public static final Registry<BlockTintType<?>> BLOCK_TINT_TYPE = BuiltInRegistries.BUILDER.registerSimple(BuiltInBlockTintTypeRegistryKey.BLOCK_TINT_TYPE, BlockTintTypes::bootstrap);

}

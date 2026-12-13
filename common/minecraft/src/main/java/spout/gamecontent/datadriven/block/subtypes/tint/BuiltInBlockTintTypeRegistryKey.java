package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import spout.util.minecraft.registry.RegistryKeyUtil;

/**
 * Holder for {@link #BLOCK_TINT_TYPE}.
 *
 * <p>
 * Analogous to {@link Registries}.
 * </p>
 */
public final class BuiltInBlockTintTypeRegistryKey {

    private BuiltInBlockTintTypeRegistryKey() {
        throw new UnsupportedOperationException();
    }

    /**
     * Key for {@link BuiltInBlockTintTypeRegistry#BLOCK_TINT_TYPE}.
     */
    public static final ResourceKey<Registry<BlockTintType<?>>> BLOCK_TINT_TYPE = RegistryKeyUtil.createWithSpoutNamespace("block_tint_type");

}

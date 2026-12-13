package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * This class stores the defined block tints for custom blocks.
 * It cannot be used to define custom block tints for vanilla blocks.
 *
 * <p>
 * This is only used on the server side.
 * </p>
 */
public final class CustomBlockTintRegistry {

    private CustomBlockTintRegistry() {
        throw new UnsupportedOperationException();
    }

    private static final IdentityHashMap<Block, List<BlockTint>> tints = new IdentityHashMap<>();

    public static @Nullable List<BlockTint> get(Block block) {
        return tints.get(block);
    }

    public static void set(Block block, BlockTint tint) {
        set(block, List.of(tint));
    }

    public static void set(Block block, List<BlockTint> tints) {
        CustomBlockTintRegistry.tints.put(block, tints);
    }

}

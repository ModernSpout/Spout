package spout.gamecontent.datadriven.block.subtypes.tint;

import org.jspecify.annotations.Nullable;
import java.util.ServiceLoader;

/**
 * A proxy for {@link net.minecraft.client.color.block.BlockTintSources}.
 */
public interface BlockTintSourcesService {

    final class Provider {

        private Provider() {
            throw new UnsupportedOperationException();
        }

        private static @Nullable BlockTintSourcesService INSTANCE = null;

        public static BlockTintSourcesService get() {
            if (INSTANCE == null) {
                INSTANCE = ServiceLoader.load(BlockTintSourcesService.class).findFirst().get();
            }
            return INSTANCE;
        }

    }

    Object constant(int color);

    Object constant(int colorInHand, int colorInWorld);

    Object doubleTallGrass();

    Object grass();

    Object grassBlock();

    Object sugarCane();

    Object foliage();

    Object dryFoliage();

    Object water();

    Object waterParticles();

    Object redstone();

    Object stem();

    Object spout$lilyPad();

}

package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSources;

/**
 * The implementation of {@link BlockTintSourcesService}.
 */
public final class BlockTintSourcesServiceImpl implements BlockTintSourcesService {

    @Override
    public Object constant(final int color) {
        return BlockTintSources.constant(color);
    }

    @Override
    public Object constant(final int colorInHand, final int colorInWorld) {
        return BlockTintSources.constant(colorInHand, colorInWorld);
    }

    @Override
    public Object doubleTallGrass() {
        return BlockTintSources.doubleTallGrass();
    }

    @Override
    public Object grass() {
        return BlockTintSources.grass();
    }

    @Override
    public Object grassBlock() {
        return BlockTintSources.grassBlock();
    }

    @Override
    public Object sugarCane() {
        return BlockTintSources.sugarCane();
    }

    @Override
    public Object foliage() {
        return BlockTintSources.foliage();
    }

    @Override
    public Object dryFoliage() {
        return BlockTintSources.dryFoliage();
    }

    @Override
    public Object water() {
        return BlockTintSources.water();
    }

    @Override
    public Object waterParticles() {
        return BlockTintSources.waterParticles();
    }

    @Override
    public Object redstone() {
        return BlockTintSources.redstone();
    }

    @Override
    public Object stem() {
        return BlockTintSources.stem();
    }

    @Override
    public Object spout$lilyPad() {
        return BlockTintSources.constant(BlockColors.LILY_PAD_DEFAULT, BlockColors.LILY_PAD_IN_WORLD);
    }

}

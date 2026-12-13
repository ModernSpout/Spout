package spout.gamecontent.datadriven.block.subtypes.tint;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import spout.branding.SpoutNamespace;

public final class BlockTintTypes {

    public static final BlockTintType<?> CONSTANT = register("constant", new BlockTintType<>(
        ConstantBlockTint.CODEC
    ));
    public static final BlockTintType<?> DOUBLE_TALL_GRASS = register("double_tall_grass", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.DOUBLE_TALL_GRASS, () -> BlockTintSourcesService.Provider.get().doubleTallGrass()).getCodec()
    ));
    public static final BlockTintType<?> DRY_FOLIAGE = register("dry_foliage", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.DRY_FOLIAGE, () -> BlockTintSourcesService.Provider.get().dryFoliage()).getCodec()
    ));
    public static final BlockTintType<?> FOLIAGE = register("foliage", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.FOLIAGE, () -> BlockTintSourcesService.Provider.get().foliage()).getCodec()
    ));
    public static final BlockTintType<?> GRASS = register("grass", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.GRASS, () -> BlockTintSourcesService.Provider.get().grass()).getCodec()
    ));
    public static final BlockTintType<?> GRASS_BLOCK = register("grass_block", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.GRASS_BLOCK, () -> BlockTintSourcesService.Provider.get().grassBlock()).getCodec()
    ));
    public static final BlockTintType<?> LILY_PAD = register("lily_pad", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.LILY_PAD, () -> BlockTintSourcesService.Provider.get().spout$lilyPad()).getCodec()
    ));
    public static final BlockTintType<?> REDSTONE = register("redstone", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.REDSTONE, () -> BlockTintSourcesService.Provider.get().redstone()).getCodec()
    ));
    public static final BlockTintType<?> STEM = register("stem", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.STEM, () -> BlockTintSourcesService.Provider.get().stem()).getCodec()
    ));
    public static final BlockTintType<?> SUGAR_CANE = register("sugar_cane", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.SUGAR_CANE, () -> BlockTintSourcesService.Provider.get().sugarCane()).getCodec()
    ));
    public static final BlockTintType<?> WATER = register("water", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.WATER, () -> BlockTintSourcesService.Provider.get().water()).getCodec()
    ));
    public static final BlockTintType<?> WATER_PARTICLES = register("water_particles", new BlockTintType<>(
        new UnitBlockTint(() -> BlockTintTypes.WATER_PARTICLES, () -> BlockTintSourcesService.Provider.get().waterParticles()).getCodec()
    ));

    private BlockTintTypes() {
        throw new UnsupportedOperationException();
    }

    private static BlockTintType<?> register(String path, BlockTintType<?> value) {
        return register(Identifier.fromNamespaceAndPath(SpoutNamespace.SPOUT, path), value);
    }

    private static BlockTintType<?> register(Identifier id, BlockTintType<?> value) {
        return Registry.register(BuiltInBlockTintTypeRegistry.BLOCK_TINT_TYPE, id, value);
    }

    public static BlockTintType<?> bootstrap(Registry<BlockTintType<?>> registry) {
        return WATER_PARTICLES;
    }

}
